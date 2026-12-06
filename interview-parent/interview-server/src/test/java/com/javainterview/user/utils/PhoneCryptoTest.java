package com.javainterview.user.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.javainterview.user.config.PhoneCryptoProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 手机号加密与查找哈希。
 */
class PhoneCryptoTest {

    private static final String PHONE = "13800008000";

    private PhoneCrypto phoneCrypto;

    @BeforeEach
    void setUp() {
        PhoneCryptoProperties properties = new PhoneCryptoProperties();
        properties.setAesKey("ZGV2LXBob25lLWFlcy1rZXktMDEyMzQ1Njc4OWFiY2Q=");
        properties.setHmacKey("dev-phone-hmac-key-0123456789abcdef");
        phoneCrypto = new PhoneCrypto(properties);
    }

    @Test
    void should_round_trip_when_encrypt_then_decrypt() {
        String cipherText = phoneCrypto.encrypt(PHONE);

        assertNotEquals(PHONE, cipherText);
        assertFalse(cipherText.contains(PHONE));
        assertEquals(PHONE, phoneCrypto.decrypt(cipherText));
    }

    @Test
    void should_generate_different_cipher_when_same_phone_encrypted_twice() {
        assertNotEquals(phoneCrypto.encrypt(PHONE), phoneCrypto.encrypt(PHONE));
    }

    @Test
    void should_keep_hash_stable_when_same_phone() {
        String first = phoneCrypto.hash(PHONE);

        assertEquals(64, first.length());
        assertEquals(first, phoneCrypto.hash(PHONE));
        assertNotEquals(first, phoneCrypto.hash("13900009000"));
    }
}
