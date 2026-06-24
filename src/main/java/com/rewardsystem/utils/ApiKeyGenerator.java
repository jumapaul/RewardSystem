package com.rewardsystem.utils;

import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class ApiKeyGenerator {
    private ApiKeyGenerator() {
        /* This utility class should not be instantiated */
    }

    private static final SecureRandom random = new SecureRandom();

    public static String createRawKey(){
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); //Converts a readable string
    }

    public static String hashKey(String rawKey){
        return DigestUtils.sha256Hex(rawKey);
    }
}
