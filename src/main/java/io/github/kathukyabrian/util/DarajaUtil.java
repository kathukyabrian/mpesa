package io.github.kathukyabrian.util;

import javax.crypto.Cipher;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;

public class DarajaUtil {
    private static final String CERTIFICATE_PATH = "/certs/mpesa-production.cer";

    public static String generateTimestamp() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        return simpleDateFormat.format(new Date());
    }

    public static String generatePassword(String shortCode, String passKey, String timestamp) {
        String rawPassword = shortCode + passKey + timestamp;
        return Base64.getEncoder().encodeToString(rawPassword.getBytes(StandardCharsets.UTF_8));
    }

    public static String generateAccessToken(String consumerKey, String consumerSecret) {
        String rawAccessToken = consumerKey + ":" + consumerSecret;
        return Base64.getEncoder().encodeToString(rawAccessToken.getBytes(StandardCharsets.UTF_8));
    }

    public static String encryptUsingPublicKey(String text) {
        try {
            X509Certificate certificate = loadCertificate();
            PublicKey publicKey = certificate.getPublicKey();
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encryptedPassword = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedPassword);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private static X509Certificate loadCertificate() throws Exception {

        try (InputStream inputStream =
                     DarajaUtil.class
                             .getResourceAsStream(CERTIFICATE_PATH)) {

            if (inputStream == null) {
                throw new IllegalStateException(
                        "Certificate not found: " + CERTIFICATE_PATH
                );
            }

            CertificateFactory certificateFactory =
                    CertificateFactory.getInstance("X.509");

            return (X509Certificate) certificateFactory
                    .generateCertificate(inputStream);
        }
    }
}
