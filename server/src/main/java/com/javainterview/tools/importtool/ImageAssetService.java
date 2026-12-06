package com.javainterview.tools.importtool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.framework.config.MinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.SetBucketPolicyArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 图片转 JPG 并上传 MinIO；来源 URL 从 manifest.json 回填。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ImageAssetService {

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;
    private final ImportProperties importProperties;
    private final ObjectMapper objectMapper;

    private Map<String, String> manifestSourceUrls;
    private boolean bucketReady;

    public void prepareBucket() {
        if (bucketReady) {
            return;
        }
        String bucket = importProperties.getBucket();
        try {
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("创建 MinIO bucket: {}", bucket);
            }
            String policy = """
                    {"Version":"2012-10-17","Statement":[{"Effect":"Allow",
                    "Principal":{"AWS":["*"]},"Action":["s3:GetObject"],
                    "Resource":["arn:aws:s3:::%s/*"]}]}
                    """.formatted(bucket);
            minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                    .bucket(bucket)
                    .config(policy)
                    .build());
            bucketReady = true;
        } catch (Exception exception) {
            throw new IllegalStateException("初始化 MinIO bucket 失败", exception);
        }
    }

    public ImageInfo importImage(Path imagePath, long questionId, String relativePath) {
        try {
            BufferedImage source = ImageIO.read(imagePath.toFile());
            if (source == null) {
                throw new IllegalStateException("无法解析图片: " + imagePath);
            }
            byte[] jpg = toJpeg(source);
            String hash = sha256(jpg).substring(0, 20);
            String objectKey = "question/" + questionId + "/" + hash + ".jpg";
            boolean exists = objectExists(objectKey);
            if (!exists) {
                minioClient.putObject(PutObjectArgs.builder()
                        .bucket(importProperties.getBucket())
                        .object(objectKey)
                        .stream(new ByteArrayInputStream(jpg), jpg.length, -1)
                        .contentType("image/jpeg")
                        .build());
            }
            String base = importProperties.getPublicBaseUrl();
            String url = base.endsWith("/") ? base + objectKey : base + "/" + objectKey;
            return new ImageInfo(objectKey, url, jpg.length, source.getWidth(), source.getHeight(),
                    "jpg", sourceUrl(relativePath));
        } catch (Exception exception) {
            throw new IllegalStateException("图片导入失败: " + imagePath, exception);
        }
    }

    private boolean objectExists(String objectKey) throws Exception {
        try {
            minioClient.statObject(StatObjectArgs.builder()
                    .bucket(importProperties.getBucket())
                    .object(objectKey)
                    .build());
            return true;
        } catch (ErrorResponseException exception) {
            return false;
        }
    }

    private byte[] toJpeg(BufferedImage source) throws IOException {
        BufferedImage rgb = new BufferedImage(source.getWidth(), source.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = rgb.createGraphics();
        try {
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(source, 0, 0, null);
        } finally {
            graphics.dispose();
        }
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (ImageOutputStream stream = ImageIO.createImageOutputStream(output)) {
            writer.setOutput(stream);
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(0.85f);
            writer.write(null, new IIOImage(rgb, null, null), param);
        } finally {
            writer.dispose();
        }
        return output.toByteArray();
    }

    private String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 不可用", exception);
        }
    }

    private String sourceUrl(String relativePath) {
        if (manifestSourceUrls == null) {
            manifestSourceUrls = loadManifest();
        }
        return manifestSourceUrls.get(relativePath.replace('\\', '/'));
    }

    private Map<String, String> loadManifest() {
        Path manifest = Path.of(importProperties.getRootDir(), "images", "manifest.json");
        Map<String, String> result = new LinkedHashMap<>();
        if (!Files.isRegularFile(manifest)) {
            log.warn("manifest.json 不存在: {}", manifest);
            return result;
        }
        try {
            JsonNode root = objectMapper.readTree(manifest.toFile());
            for (JsonNode item : root.path("items")) {
                String local = item.path("local").asText("");
                String source = item.path("source_url").asText("");
                if (!local.isEmpty()) {
                    result.put(local.replace('\\', '/'), source);
                }
            }
        } catch (IOException exception) {
            log.warn("读取 manifest.json 失败", exception);
        }
        return result;
    }

    /**
     * 导入图片后的元数据。
     */
    public record ImageInfo(String objectKey, String url, int fileSize, int width, int height,
                            String format, String sourceUrl) {
    }
}
