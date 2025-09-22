package com.alvaro.streaming.buissness;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

@Configuration
public class S3Config {
    @Value("${app.storage.endpoint}") URI endpoint;
    @Value("${app.storage.region}") String region;
    @Value("${app.storage.accessKey}") String accessKey;
    @Value("${app.storage.secretKey}") String secretKey;


    private StaticCredentialsProvider creds() {
        return StaticCredentialsProvider.create(
                AwsBasicCredentials.create(accessKey, secretKey));
    }

    private S3Configuration s3cfg() {
        return S3Configuration.builder().pathStyleAccessEnabled(true).build();
    }

    @Bean
    S3Client s3() {
        return S3Client.builder()
                .region(Region.of(region))
                .endpointOverride(endpoint)
                .credentialsProvider(creds())
                .serviceConfiguration(s3cfg())
                .build();
    }

    @Bean
    S3Presigner presigner() {
        return S3Presigner.builder()
                .region(Region.of(region))
                .endpointOverride(endpoint)
                .credentialsProvider(creds())
                .serviceConfiguration(s3cfg())
                .build();
    }
}
