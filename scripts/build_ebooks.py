#!/usr/bin/env python3
"""把 Project Gutenberg EPUB 电子书解析为「章节 HTML」JSON，供后端 / R2 使用。

用法（在仓库根或任意目录）：
    python API/scripts/build_ebooks.py \
        --source "D:/yylibrary/final exam homework/literary-ebooks-20-classics/ebooks-20" \
        --meta   API/scripts/ebooks-meta.json \
        --out    ".tmp-ebooks/build"

产物：
    <out>/epub/{code}.epub      原样拷贝的 EPUB 文件（上传 R2：ebooks/epub/）
    <out>/content/{code}.json   解析后的章节内容（上传 R2：ebooks/content/）
    <out>/manifest.json         汇总信息（章节数 / 字数 / 字数统计），便于核对

设计要点：
- 只依赖 Python 标准库（zipfile + html.parser + re），无需第三方包；
- 自动剥离 Project Gutenberg 的版权页 / 许可页（START/END 标记）；
- 白名单标签 + 去除全部属性（含 on* 事件、style、<script>/<img>），杜绝 XSS；
- 章节标题优先取正文首段/小标题中的「第X回/章」「CHAPTER X」，否则回退 NCX 标签或「第 N 节」。
"""

from __future__ import annotations

import argparse
import html as html_lib
import json
import os
import re
import shutil
import zipfile
from html.parser import HTMLParser
from pathlib import Path

ALLOWED_TAGS = {
    "p", "br", "hr", "h1", "h2", "h3", "h4", "h5", "h6",
    "blockquote", "em", "strong", "b", "i", "u", "ul", "ol", "li",
    "span",
}
VOID_TAGS = {"br", "hr"}
GENERIC_TITLE = re.compile(
    r"^(the project gutenberg|project gutenberg|the full project gutenberg|contents\.?|"
    r"table of contents|transcriber|produced by|\*\*\*|front matter|copyright)",
    re.I,
)


class TextExtractor(HTMLParser):
    """从 HTML 片段提取纯文本（用于标题推断）。"""

    def __init__(self) -> None:
        super().__init__(convert_charrefs=True)
        self.parts: list[str] = []
        self._skip = 0

    def handle_starttag(self, tag, attrs):
        if tag in ("script", "style"):
            self._skip += 1

    def handle_endtag(self, tag):
        if tag in ("script", "style") and self._skip:
            self._skip -= 1

    def handle_data(self, data):
        if not self._skip:
            self.parts.append(data)

    def text(self) -> str:
        return re.sub(r"\s+", " ", "".join(self.parts)).strip()


class BodySanitizer(HTMLParser):
    """把 XHTML 正文重建为白名单标签的安全 HTML 片段（不带任何属性）。"""

    def __init__(self) -> None:
        super().__init__(convert_charrefs=True)
        self.out: list[str] = []
        self._skip = 0
        self._open: list[str] = []

    def handle_starttag(self, tag, attrs):
        tag = tag.lower()
        if tag in ("script", "style", "svg"):
            self._skip += 1
            return
        if self._skip:
            return
        if tag in ("img", "image", "link", "meta", "iframe", "object", "embed", "video", "audio", "input"):
            return
        if tag in ALLOWED_TAGS:
            if tag in VOID_TAGS:
                self.out.append(f"<{tag}/>")
            else:
                self.out.append(f"<{tag}>")
                self._open.append(tag)
        # 其他标签（a/font/center/section/table...）只保留其中文字，不输出标签

    def handle_startendtag(self, tag, attrs):
        tag = tag.lower()
        if self._skip:
            return
        if tag in VOID_TAGS:
            self.out.append(f"<{tag}/>")

    def handle_endtag(self, tag):
        tag = tag.lower()
        if tag in ("script", "style", "svg"):
            if self._skip:
                self._skip -= 1
            return
        if self._skip:
            return
        if tag in ALLOWED_TAGS and tag not in VOID_TAGS:
            # 容错：只在栈中存在时才闭合，避免多余结束标签
            if tag in self._open:
                while self._open:
                    top = self._open.pop()
                    self.out.append(f"</{top}>")
                    if top == tag:
                        break

    def handle_data(self, data):
        if self._skip:
            return
        text = data.replace("\u00a0", " ").replace("\r\n", "\n").replace("\r", "\n")
        text = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        self.out.append(text)

    def result(self) -> str:
        while self._open:
            self.out.append(f"</{self._open.pop()}>")
        html = "".join(self.out)
        # 清理空段落与过多空行
        html = re.sub(r"<p>\s*</p>", "", html)
        html = re.sub(r"\n{3,}", "\n\n", html)
        return html.strip()


# ------------------------------------------------------------------ EPUB 解析


def normalize_zip_names(zf: zipfile.ZipFile) -> dict[str, str]:
    """把 zip 内路径统一为 POSIX 风格（有的 Windows 打包用反斜杠）。"""
    return {name.replace("\\", "/"): name for name in zf.namelist()}


def read_opf(zf: zipfile.ZipFile, names: dict[str, str]) -> tuple[str, dict, list[str]]:
    container = zf.read(names["META-INF/container.xml"]).decode("utf-8", "replace")
    m = re.search(r'full-path="([^"]+)"', container)
    if not m:
        raise ValueError("container.xml 中找不到 OPF 路径")
    opf_path = m.group(1).replace("\\", "/")
    opf = zf.read(names[opf_path]).decode("utf-8", "replace")

    items: dict[str, dict] = {}
    for tag in re.findall(r"<item\b[^>]*/?>", opf):
        attrs = dict(re.findall(r'([\w:-]+)="([^"]*)"', tag))
        if attrs.get("id"):
            items[attrs["id"]] = attrs
    spine = re.findall(r'<itemref\b[^>]*idref="([^"]+)"', opf)
    return opf_path, items, spine


def read_ncx_labels(zf: zipfile.ZipFile, names: dict[str, str], base: str, items: dict) -> dict[str, str]:
    """返回 {内容文件相对路径(去锚点): 目录标题}。"""
    ncx_items = [v for v in items.values() if "ncx" in (v.get("media-type") or "")]
    if not ncx_items:
        return {}
    ncx_path = os.path.normpath(os.path.join(base, ncx_items[0]["href"])).replace("\\", "/")
    if ncx_path not in names:
        return {}
    ncx = zf.read(names[ncx_path]).decode("utf-8", "replace")
    mapping: dict[str, str] = {}
    for block in re.findall(r"<navPoint\b.*?</navPoint>", ncx, re.S):
        text_m = re.search(r"<text>(.*?)</text>", block, re.S)
        src_m = re.search(r'<content\b[^>]*src="([^"]+)"', block)
        if text_m and src_m:
            label = html_lib.unescape(re.sub(r"<[^>]+>", "", text_m.group(1))).strip()
            src = src_m.group(1).split("#")[0].split("?")[0]
            path = os.path.normpath(os.path.join(base, src)).replace("\\", "/")
            if label and not GENERIC_TITLE.match(label):
                mapping.setdefault(path, label)
    return mapping


def strip_boilerplate(body: str) -> str:
    """裁掉 Project Gutenberg 的版权头页与许可尾页。"""
    start_marker = "START OF THE PROJECT GUTENBERG EBOOK"
    pos = body.find(start_marker)
    if pos >= 0:
        end = body.find("***", pos + len(start_marker))
        if end >= 0:
            body = body[end + 3:]
    end_marker = "END OF THE PROJECT GUTENBERG EBOOK"
    pos = body.find(end_marker)
    if pos >= 0:
        begin = body.rfind("***", 0, pos)
        body = body[: begin if begin >= 0 else pos]
    return body


def inner_body(doc: str) -> str:
    m = re.search(r"<body[^>]*>(.*)</body>", doc, re.S | re.I)
    return m.group(1) if m else doc


def plain_text(fragment: str) -> str:
    ex = TextExtractor()
    ex.feed(fragment)
    return ex.text()


BOILERPLATE_P = re.compile(
    r"<p>\s*(?:Produced by|E-text prepared|Prepared by|Updated editions|Language:?|Character set|"
    r"Transcriber|HTML version|This eBook|[^<]*Project Gutenberg[^<]*)[^<]*</p>",
    re.I,
)


def clean_chapter_html(fragment: str) -> str:
    s = BodySanitizer()
    s.feed(fragment)
    out = s.result()
    out = BOILERPLATE_P.sub("", out)
    out = re.sub(r"^(?:\s*<p>\s*</p>)+", "", out)
    return out.strip()


CN_VOL = re.compile(r"^卷\s*[〇零一二三四五六七八九十百]+$")
CN_STORY = re.compile(r"^〈[^〉]{1,20}〉$")
CN_LUNYU = re.compile(r"^[\u4e00-\u9fff]{2,8}第[一二三四五六七八九十]+$")
EN_HEAD = re.compile(r"^(CHAPTER|BOOK|PART|ACT|SCENE|STAVE|LETTER)\b", re.I)
BLOCK_RE = re.compile(r"<(p|h[1-6])>(.*?)</\1>", re.S)


def is_heading(tag: str, text: str) -> bool:
    s = text.strip()
    if not s or len(s) > 80 or GENERIC_TITLE.match(s):
        return False
    if tag in ("h1", "h2", "h3", "h4"):
        return True
    if s.startswith("楔子"):
        return True
    if re.match(r"^第\s*[〇零一二三四五六七八九十百千万两0-9]{1,10}\s*[回章节卷篇折出齣](?=\s|$|[：:—－-])", s):
        return True
    if CN_VOL.match(s) or CN_STORY.match(s) or CN_LUNYU.match(s):
        return True
    if EN_HEAD.match(s):
        return True
    return False


def split_into_chapters(fragment: str, language: str) -> list[tuple[str | None, str]]:
    """把一份 spine 文档按内部「第X回 / CHAPTER X」等标题切成更细的章节。"""
    blocks = list(BLOCK_RE.finditer(fragment))
    heads = [i for i, b in enumerate(blocks) if is_heading(b.group(1), plain_text(b.group(2)))]
    if len(heads) <= 1:
        return [(None, fragment)]
    parts: list[tuple[str | None, str]] = []
    for j, h in enumerate(heads):
        start = blocks[h].start()
        end = blocks[heads[j + 1]].start() if j + 1 < len(heads) else len(fragment)
        html = fragment[start:end].strip()
        txt = plain_text(html)
        if len(txt) < 200:
            continue
        if "FULL PROJECT GUTENBERG" in txt.upper() or "PROJECT GUTENBERG LICENSE" in txt.upper():
            continue
        if "CONTENTS" in txt.upper() and txt.upper().count("CHAPTER") >= 3 and len(txt) < 6000:
            continue
        title = re.sub(r"\s+", " ", plain_text(blocks[h].group(2))).strip()
        title = re.sub(r"[—–\-_=~·]{2,}", " ", title).strip()
        parts.append((title[:60], html))
    # 目录页识别：大量极短小节
    if len(parts) >= 8:
        import statistics
        med = statistics.median(len(plain_text(h)) for _, h in parts)
        if med < 120:
            return []
    return parts or [(None, fragment)]


def infer_title(fragment: str, text: str, idx: int, language: str, ncx_label: str | None) -> str:
    # 1) 显式标题标签
    for tag in ("h1", "h2", "h3", "h4"):
        m = re.search(rf"<{tag}>(.*?)</{tag}>", fragment, re.S)
        if m:
            t = plain_text(m.group(1))
            if t and not GENERIC_TITLE.match(t) and len(t) <= 80:
                return t[:60]
    # 2) 正文首段中的「第X回 / CHAPTER X / 楔子」
    first_para = re.search(r"<p>(.*?)</p>", fragment, re.S)
    head_text = plain_text(first_para.group(1)) if first_para else text
    head_text = re.sub(r"[—–\-_=~·]{2,}", " ", head_text.strip())
    head_text = re.sub(r"\s+", " ", head_text).strip()
    if head_text.startswith("楔子"):
        m = re.match(r"^(楔子(?:\s+[^\s。！？，；：]{2,14}){0,2})", head_text)
        if m:
            return m.group(1)[:60]
    m = re.match(
        r"^(第\s*[〇零一二三四五六七八九十百千万两0-9]{1,10}\s*[回章节卷篇折出齣])"
        r"\s*[：:、.．\s]*([^。！？\n]{0,26})",
        head_text,
    )
    if m:
        extra = m.group(2).strip(" ，,、：:—.-")
        title = f"{m.group(1)} {extra}".strip()
        return title[:60] if len(extra) >= 2 else m.group(1)
    m = re.match(
        r"^((?:CHAPTER|BOOK|PART|ACT|SCENE|STAVE|LETTER|Section|Chapter|Book|Part|Act|Scene)\b"
        r"[^\n]{0,60})",
        head_text,
        re.I,
    )
    if m:
        return re.sub(r"\s+", " ", m.group(1)).strip(" .　")[:60]
    # 3) NCX 目录标题
    if ncx_label and not GENERIC_TITLE.match(ncx_label):
        return ncx_label[:60]
    # 4) 极短首段（如「國風」「卷一」）直接作标题
    if 2 <= len(head_text) <= 12 and not re.search(r"[。！？，；：]", head_text):
        return head_text
    # 5) 回退
    return f"第 {idx + 1} 节" if language == "zh" else f"Section {idx + 1}"


def parse_epub(epub_path: Path, meta: dict) -> dict:
    with zipfile.ZipFile(epub_path) as zf:
        names = normalize_zip_names(zf)
        opf_path, items, spine = read_opf(zf, names)
        base = os.path.dirname(opf_path)
        ncx_labels = read_ncx_labels(zf, names, base, items)

        chapters: list[dict] = []
        total_chars = 0
        for idref in spine:
            item = items.get(idref)
            if not item:
                continue
            href = (item.get("href") or "").replace("\\", "/")
            media = (item.get("media-type") or "").lower()
            if "html" not in media and not href.lower().endswith((".html", ".htm", ".xhtml")):
                continue
            path = os.path.normpath(os.path.join(base, href)).replace("\\", "/")
            if path not in names:
                continue
            raw = zf.read(names[path]).decode("utf-8", "replace")
            body = strip_boilerplate(inner_body(raw))
            fragment = clean_chapter_html(body)
            text = plain_text(fragment)
            upper = text.upper()
            if len(text) < 400:  # 封面 / 空白页 / 极短页跳过
                continue
            if ("PROJECT GUTENBERG LICENSE" in upper or "FULL PROJECT GUTENBERG" in upper
                    or "START: FULL LICENSE" in upper or "END OF THE PROJECT GUTENBERG" in upper):
                continue
            ncx_label = ncx_labels.get(path)
            for title, html in split_into_chapters(fragment, meta.get("language", "zh")):
                chapter_text = plain_text(html)
                if len(chapter_text) < 200:
                    continue
                idx = len(chapters)
                if not title:
                    title = infer_title(html, chapter_text, idx, meta.get("language", "zh"), ncx_label)
                chapters.append({"index": idx, "title": title, "html": html})
                total_chars += len(chapter_text)
        return {
            "code": meta["code"],
            "gutenbergId": meta.get("gutenbergId"),
            "title": meta["title"],
            "titleOriginal": meta.get("titleOriginal", ""),
            "author": meta["author"],
            "language": meta.get("language", "zh"),
            "genre": meta.get("genre", ""),
            "chapterCount": len(chapters),
            "charCount": total_chars,
            "chapters": chapters,
        }


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--source", required=True, help="EPUB 所在目录")
    ap.add_argument("--meta", required=True, help="ebooks-meta.json 路径")
    ap.add_argument("--out", required=True, help="输出目录")
    args = ap.parse_args()

    source = Path(args.source)
    metas = json.loads(Path(args.meta).read_text(encoding="utf-8"))
    out = Path(args.out)
    (out / "epub").mkdir(parents=True, exist_ok=True)
    (out / "content").mkdir(parents=True, exist_ok=True)

    manifest = []
    for meta in metas:
        epub = source / meta["file"]
        if not epub.exists():
            print(f"[MISS] {meta['code']}: {epub}")
            continue
        book = parse_epub(epub, meta)
        shutil.copyfile(epub, out / "epub" / f"{meta['code']}.epub")
        (out / "content" / f"{meta['code']}.json").write_text(
            json.dumps(book, ensure_ascii=False, separators=(",", ":")), encoding="utf-8"
        )
        manifest.append({
            "code": meta["code"],
            "title": meta["title"],
            "language": meta["language"],
            "chapterCount": book["chapterCount"],
            "charCount": book["charCount"],
            "fileSize": epub.stat().st_size,
        })
        print(f"[OK] {meta['code']:<40} chapters={book['chapterCount']:<3} chars={book['charCount']}")

    (out / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"\n共 {len(manifest)} 本，输出目录 {out}")


if __name__ == "__main__":
    main()
