package com.bank.security;

import com.bank.config.JwtConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class RsaKeyProvider {

    private static final int KEY_SIZE = 2048;

    private final PrivateKey privateKey;
    private final PublicKey publicKey;

    public RsaKeyProvider(JwtConfig jwtConfig) {
        KeyPair keyPair = loadKeyPair(jwtConfig);
        this.privateKey = keyPair.getPrivate();
        this.publicKey = keyPair.getPublic();
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    private KeyPair loadKeyPair(JwtConfig jwtConfig) {
        String privateKeyMaterial = firstText(readKey(jwtConfig.getPrivateKeyPath()), jwtConfig.getPrivateKey());
        String publicKeyMaterial = firstText(readKey(jwtConfig.getPublicKeyPath()), jwtConfig.getPublicKey());

        if (StringUtils.hasText(privateKeyMaterial) || StringUtils.hasText(publicKeyMaterial)) {
            if (!StringUtils.hasText(privateKeyMaterial) || !StringUtils.hasText(publicKeyMaterial)) {
                throw new IllegalStateException("Both jwt.private-key and jwt.public-key must be configured for RS256");
            }
            return parseKeyPair(privateKeyMaterial, publicKeyMaterial);
        }

        return generateDevelopmentKeyPair();
    }

    private String readKey(String path) {
        if (!StringUtils.hasText(path)) {
            return null;
        }
        try {
            return Files.readString(Path.of(path));
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to read JWT key file: " + path, ex);
        }
    }

    private String firstText(String first, String second) {
        return StringUtils.hasText(first) ? first : second;
    }

    private KeyPair parseKeyPair(String privateKeyMaterial, String publicKeyMaterial) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PrivateKey parsedPrivateKey = keyFactory.generatePrivate(
                    new PKCS8EncodedKeySpec(decodePem(privateKeyMaterial))
            );
            PublicKey parsedPublicKey = keyFactory.generatePublic(
                    new X509EncodedKeySpec(decodePem(publicKeyMaterial))
            );
            return new KeyPair(parsedPublicKey, parsedPrivateKey);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Invalid RSA JWT key material", ex);
        }
    }

    private byte[] decodePem(String keyMaterial) {
        String normalized = keyMaterial
                .replace("\\n", "\n")
                .replaceAll("-----BEGIN [A-Z ]+-----", "")
                .replaceAll("-----END [A-Z ]+-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(normalized);
    }

    private KeyPair generateDevelopmentKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(KEY_SIZE);
            return generator.generateKeyPair();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Unable to generate RSA key pair", ex);
        }
    }
}
