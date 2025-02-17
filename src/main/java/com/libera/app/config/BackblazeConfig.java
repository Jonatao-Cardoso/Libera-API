package com.libera.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.backblaze.b2.client.B2StorageClient;
import com.backblaze.b2.client.B2StorageClientFactory;
import com.backblaze.b2.client.exceptions.B2Exception;

@Configuration
public class BackblazeConfig {

    @Value("${b2.application-key-id}")
    private String applicationKeyId;

    @Value("${b2.application-key}")
    private String applicationKey;

    @Value("${b2.bucket-name}")
    private String bucketName;

    @Bean
    public B2StorageClient b2Client() throws B2Exception {
        return B2StorageClientFactory.createDefaultFactory().create(applicationKeyId, applicationKey, bucketName);
    }
}
