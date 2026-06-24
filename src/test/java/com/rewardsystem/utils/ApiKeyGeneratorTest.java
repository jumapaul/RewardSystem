package com.rewardsystem.utils;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

// If you can process and invoice and send today, the cheque can also be processed today.

class ApiKeyGeneratorTest {

    @Test
    void shouldGenerateRandomKeyOfBase64Encoding() {
        String apiKey = ApiKeyGenerator.createRawKey();

        assertNotNull(apiKey);
        assertDoesNotThrow(() -> Base64.getUrlDecoder().decode(apiKey));
    }

    @Test
    void shouldGenerateKeyOfExpectedLength() {
        String apiKey = ApiKeyGenerator.createRawKey();

        //32-bytes without padding = 43 char
        assertEquals(43, apiKey.length());
    }

    @Test
    void shouldGenerateUniqueKeys() {

        //When
        String firstApiKey = ApiKeyGenerator.createRawKey();
        String secondApiKey = ApiKeyGenerator.createRawKey();

        //Then
        assertNotEquals(firstApiKey, secondApiKey);
    }

    @Test
    void shouldHashKeyToSha256() {
        //When
        String apiKey = ApiKeyGenerator.createRawKey();

        String hashedKey = ApiKeyGenerator.hashKey(apiKey);

        assertNotNull(hashedKey);
        //Hash always produce 64 hex char
        assertEquals(64, hashedKey.length());
    }

    @Test
    void shouldProduceSameHashKeyForSameInput() {
        //When
        String apiKey = ApiKeyGenerator.createRawKey();

        String hash1 = ApiKeyGenerator.hashKey(apiKey);
        String hash2 = ApiKeyGenerator.hashKey(apiKey);

        assertEquals(hash1, hash2);
    }

    @Test
    void shouldProduceDifferentHasKeyForDifferentInputs() {
        //When
        String api1 = ApiKeyGenerator.createRawKey();
        String api2 = ApiKeyGenerator.createRawKey();

        //then
        String hash1 = ApiKeyGenerator.hashKey(api1);
        String hash2 = ApiKeyGenerator.hashKey(api2);

        assertNotEquals(hash1, hash2);
    }
}