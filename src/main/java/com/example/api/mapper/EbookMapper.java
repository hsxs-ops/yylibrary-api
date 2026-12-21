package com.example.api.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.api.entity.Ebook;
import com.example.api.vo.EbookDetailVO;
import com.example.api.vo.EbookSummaryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 电子书表 Mapper（注解 SQL，无 XML）。仅返回 {@code ebook.status=1 AND book.status=1} 的记录。
 */
@Mapper
public interface EbookMapper extends BaseMapper<Ebook> {

	/** 公开电子书列表（含图书与分类信息）；keyword 匹配书名，language 精确匹配，按 ebook.id 升序 */
	@Select("""
			<script>
			SELECT e.book_id, e.ebook_code, e.language, e.genre, e.chapter_count, e.char_count,
			       e.file_size, e.epub_key, e.status, b.title, b.author, b.summary,
			       b.category_id, c.name AS categoryName, b.cover_url
			FROM ebook e
			JOIN book b ON b.id = e.book_id
			LEFT JOIN book_category c ON c.id = b.category_id
			<where>
				e.status = 1 AND b.status = 1
				<if test="keyword != null and keyword != ''">
					AND b.title LIKE CONCAT('%', #{keyword}, '%')
				</if>
				<if test="language != null and language != ''">
					AND e.language = #{language}
				</if>
			</where>
			ORDER BY e.id ASC
			</script>
			""")
	List<EbookSummaryVO> selectPublicList(@Param("keyword") String keyword, @Param("language") String language);

	/** 按 bookId 查询电子书详情（含 content_key / epub_key 与图书信息），不存在或已下架返回 null */
	@Select("""
			SELECT e.id, e.book_id, e.ebook_code, e.language, e.genre, e.chapter_count, e.char_count,
			       e.file_size, e.content_key, e.epub_key, e.status,
			       b.title, b.author, b.summary, b.category_id, c.name AS categoryName, b.cover_url
			FROM ebook e
			JOIN book b ON b.id = e.book_id
			LEFT JOIN book_category c ON c.id = b.category_id
			WHERE e.book_id = #{bookId} AND e.status = 1 AND b.status = 1
			LIMIT 1
			""")
	EbookDetailVO selectDetailByBookId(@Param("bookId") Long bookId);

}
