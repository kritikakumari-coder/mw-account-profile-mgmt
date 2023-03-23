package com.finnomo.mw.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QcbConfig {

	@Value("${qcb.private.keystore.type}")
	private String privateKeystoreType;
	@Value("${qcb.private.keystore.path}")
	private String privateKeystorePath;
	@Value("${qcb.private.keystore.password}")
	private String privateKeystorePassword;
	@Value("${qcb.private.keystore.key}")
	private String privateKeystoreKey;

	@Value("${qcb.public.keystore.type}")
	public String publicKeystoreType;
	@Value("${qcb.public.keystore.path}")
	public String publicKeystorePath;
	@Value("${qcb.public.keystore.password}")
	public String publicKeystorePassword;
	@Value("${qcb.public.keystore.key}")
	public String publicKeystoreKey;

	private static volatile Boolean qcbHeartBeat = true;

	@Bean
	public PrivateKey privateKey() throws KeyStoreException, NoSuchAlgorithmException, CertificateException, IOException, UnrecoverableKeyException {
		KeyStore keyStore = KeyStore.getInstance(privateKeystoreType);
		keyStore.load(new FileInputStream(privateKeystorePath), privateKeystorePassword.toCharArray());
		return (PrivateKey) keyStore.getKey(privateKeystoreKey, privateKeystorePassword.toCharArray());
	}

	@Bean
	public PublicKey publicKey() throws CertificateException, IOException, KeyStoreException, NoSuchAlgorithmException {
        KeyStore keyStore = KeyStore.getInstance(publicKeystoreType);
        keyStore.load(new FileInputStream(publicKeystorePath), publicKeystorePassword.toCharArray());
        Certificate certificate = keyStore.getCertificate(publicKeystoreKey);
        return certificate.getPublicKey();
	}

	@Bean
	public Map<String, Integer> hbLimitMap() {
		return new HashMap<>();
	}

	public static Boolean isQcbHeartBeatEnabled() {
		return qcbHeartBeat;
	}

	public static void enableQcbHeartBeat() {
		if (Boolean.FALSE.equals(QcbConfig.qcbHeartBeat))
			QcbConfig.qcbHeartBeat = true;
	}

	public static void disableQcbHeartBeat() {
		if (Boolean.TRUE.equals(QcbConfig.qcbHeartBeat))
			QcbConfig.qcbHeartBeat = false;
	}
}
