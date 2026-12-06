package com.javainterview.user.utils;

import com.javainterview.common.util.DigestUtils;
import com.javainterview.user.config.PhoneCryptoProperties;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 手机号加密：AES-256-GCM 存密文，HMAC-SHA256 存查找哈希，明文不落库。
 */
@Component
@RequiredArgsConstructor
public class PhoneCrypto {

    private static final String AES = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String HMAC = "HmacSHA256";
    private static final int IV_LENGTH = 12;
    private static final int TAG_BITS = 128;
    private static final int AES_KEY_BYTES = 32;

    private final PhoneCryptoProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    private volatile SecretKeySpec aesKey;

    /**
     * 加密手机号，输出 base64(iv + 密文)。
     */
    public String encrypt(String phone) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, aesKey(), new GCMParameterSpec(TAG_BITS, iv));
            byte[] encrypted = cipher.doFinal(phone.getBytes(StandardCharsets.UTF_8));
            byte[] payload = new byte[IV_LENGTH + encrypted.length];
            System.arraycopy(iv, 0, payload, 0, IV_LENGTH);
            System.arraycopy(encrypted, 0, payload, IV_LENGTH, encrypted.length);
            return Base64.getEncoder().encodeToString(payload);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("手机号加密失败", exception);
        }
    }

    /**
     * 解密手机号，用于单元测试与后续核验场景，业务接口不返回明文。
     */
    public String decrypt(String cipherText) {
        try {
            byte[] payload = Base64.getDecoder().decode(cipherText);
            if (payload.length <= IV_LENGTH) {
                throw new IllegalArgumentException("手机号密文长度不合法");
            }
            byte[] iv = new byte[IV_LENGTH];
            System.arraycopy(payload, 0, iv, 0, IV_LENGTH);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, aesKey(), new GCMParameterSpec(TAG_BITS, iv));
            byte[] decrypted = cipher.doFinal(payload, IV_LENGTH, payload.length - IV_LENGTH);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("手机号解密失败", exception);
        }
    }

    /**
     * 手机号查找哈希，同一手机号稳定映射，用于唯一索引与后台精确搜索。
     */
    public String hash(String phone) {
        try {
            Mac mac = Mac.getInstance(HMAC);
            mac.init(new SecretKeySpec(hmacKey(), HMAC));
            return DigestUtils.toHex(mac.doFinal(phone.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("手机号哈希失败", exception);
        }
    }

    private SecretKeySpec aesKey() {
        SecretKeySpec current = aesKey;
        if (current != null) {
            return current;
        }
        if (!StringUtils.hasText(properties.getAesKey())) {
            throw new IllegalStateException("phone.crypto.aes-key 未配置");
        }
        byte[] key = Base64.getDecoder().decode(properties.getAesKey());
        if (key.length != AES_KEY_BYTES) {
            throw new IllegalStateException("phone.crypto.aes-key 必须是 32 字节 base64");
        }
        current = new SecretKeySpec(key, AES);
        aesKey = current;
        return current;
    }

    private byte[] hmacKey() {
        if (!StringUtils.hasText(properties.getHmacKey())) {
            throw new IllegalStateException("phone.crypto.hmac-key 未配置");
        }
        return properties.getHmacKey().getBytes(StandardCharsets.UTF_8);
    }
}
