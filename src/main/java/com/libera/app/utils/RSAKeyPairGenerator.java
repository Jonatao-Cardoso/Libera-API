package com.libera.app.utils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.EncodedKeySpec;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RSAKeyPairGenerator {
    private PrivateKey privateKey;
    private PublicKey publicKey;

    /*
     * public RSAKeyPairGenerator() throws NoSuchAlgorithmException {
     * KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
     * keyGen.initialize(1024); // Alterado para 2048 bits para maior segurança
     * KeyPair pair = keyGen.generateKeyPair();
     * this.privateKey = pair.getPrivate();
     * this.publicKey = pair.getPublic();
     * }
     */

    public void writeToFile(String path, byte[] key) throws IOException {
        File file = new File(path);
        file.getParentFile().mkdirs();

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(key);
        }
    }

    public void loadKeysFromResources() throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        ClassLoader classLoader = getClass().getClassLoader();

        try (InputStream publicKeyStream = classLoader.getResourceAsStream("RSA/publicKey");
                InputStream privateKeyStream = classLoader.getResourceAsStream("RSA/privateKey")) {

            if (publicKeyStream == null || privateKeyStream == null) {
                throw new FileNotFoundException("Chaves RSA não encontradas no classpath.");
            }

            // Ler chave pública
            byte[] publicKeyBytes = publicKeyStream.readAllBytes();
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(publicKeyBytes);
            this.publicKey = keyFactory.generatePublic(publicKeySpec);

            // Ler chave privada
            byte[] privateKeyBytes = privateKeyStream.readAllBytes();
            EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
            this.privateKey = keyFactory.generatePrivate(privateKeySpec);
        }
    }

    /*
     * public static void main(String[] args) {
     * try {
     * RSAKeyPairGenerator keyPairGenerator = new RSAKeyPairGenerator();
     * 
     * // Salvar as chaves em arquivos
     * keyPairGenerator.writeToFile("RSA/publicKey",
     * keyPairGenerator.getPublicKey().getEncoded());
     * keyPairGenerator.writeToFile("RSA/privateKey",
     * keyPairGenerator.getPrivateKey().getEncoded());
     * 
     * // Exibir as chaves em Base64
     * System.out.println("Public Key (Base64):");
     * System.out.println(Base64.getEncoder().encodeToString(keyPairGenerator.
     * getPublicKey().getEncoded()));
     * 
     * System.out.println("Private Key (Base64):");
     * System.out.println(Base64.getEncoder().encodeToString(keyPairGenerator.
     * getPrivateKey().getEncoded()));
     * 
     * } catch (NoSuchAlgorithmException | IOException e) {
     * e.printStackTrace();
     * }
     * }
     */
}