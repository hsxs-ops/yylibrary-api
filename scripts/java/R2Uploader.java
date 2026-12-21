import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/**
 * 将本地目录递归上传到 Cloudflare R2（S3 兼容）。
 *
 * 用法：R2_ENDPOINT=... R2_ACCESS_KEY_ID=... R2_SECRET_ACCESS_KEY=... R2_BUCKET=... \
 *       java R2Uploader <本地目录> <对象 key 前缀>
 */
public final class R2Uploader {

    private static String contentType(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".json")) {
            return "application/json; charset=utf-8";
        }
        if (n.endsWith(".epub")) {
            return "application/epub+zip";
        }
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (n.endsWith(".png")) {
            return "image/png";
        }
        return "application/octet-stream";
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("usage: R2Uploader <localDir> <keyPrefix>");
            System.exit(2);
        }
        String endpoint = System.getenv("R2_ENDPOINT");
        String accessKey = System.getenv("R2_ACCESS_KEY_ID");
        String secretKey = System.getenv("R2_SECRET_ACCESS_KEY");
        String bucket = System.getenv("R2_BUCKET");
        if (endpoint == null || accessKey == null || secretKey == null || bucket == null) {
            System.err.println("R2_* 环境变量不完整");
            System.exit(3);
        }
        Path root = Path.of(args[0]);
        String prefix = args[1].replaceAll("/+$", "");
        try (S3Client s3 = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
             Stream<Path> paths = Files.walk(root)) {
            paths.filter(Files::isRegularFile).sorted().forEach(p -> {
                String rel = root.relativize(p).toString().replace('\\', '/');
                String key = prefix + "/" + rel;
                byte[] bytes;
                try {
                    bytes = Files.readAllBytes(p);
                } catch (IOException e) {
                    throw new RuntimeException("读取失败 " + p, e);
                }
                s3.putObject(PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .contentType(contentType(rel))
                        .build(), RequestBody.fromBytes(bytes));
                System.out.println("uploaded " + key + " (" + bytes.length + " bytes)");
            });
        }
    }
}
