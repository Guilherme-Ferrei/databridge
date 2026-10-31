package com.databridge.service;

import com.databridge.config.DataBridgeProperties;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

@Service
public class CredentialCipher {
    private final SecretKeySpec key;
    private final SecureRandom random = new SecureRandom();
    public CredentialCipher(DataBridgeProperties properties) {
        byte[] raw = Base64.getUrlDecoder().decode(properties.credentialKey());
        if (raw.length != 32) throw new IllegalStateException("CREDENTIAL_ENCRYPTION_KEY must decode to 32 bytes");
        this.key = new SecretKeySpec(raw, "AES");
    }
    public String encrypt(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            byte[] iv = new byte[12]; random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            byte[] packed = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, packed, 0, iv.length); System.arraycopy(encrypted, 0, packed, iv.length, encrypted.length);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(packed);
        } catch (Exception e) { throw new IllegalStateException("Unable to encrypt credentials", e); }
    }
    public String decrypt(String value) {
        if (value == null) return null;
        try {
            byte[] packed = Base64.getUrlDecoder().decode(value); byte[] iv = java.util.Arrays.copyOfRange(packed, 0, 12);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(packed, 12, packed.length - 12), StandardCharsets.UTF_8);
        } catch (Exception e) { throw new IllegalStateException("Unable to decrypt credentials", e); }
    }
}

