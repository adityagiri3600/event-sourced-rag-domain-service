package com.eventrag.toydomain.config;

import com.eventrag.toydomain.outbox.OutboxPublisherProperties;
import java.net.URI;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;

@Configuration
@EnableConfigurationProperties(OutboxPublisherProperties.class)
public class AwsSnsConfig {

  @Bean
  public SnsClient snsClient(AwsProperties properties) {
    return SnsClient.builder()
        .region(Region.of(properties.region()))
        .credentialsProvider(
            StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
        .endpointOverride(URI.create(properties.snsEndpoint()))
        .httpClient(UrlConnectionHttpClient.create())
        .build();
  }

  @Bean
  public AwsProperties awsProperties(org.springframework.core.env.Environment environment) {
    String region = environment.getProperty("app.aws.region", "us-east-1");
    String snsEndpoint = environment.getProperty("app.aws.sns.endpoint", "http://localhost:4566");
    return new AwsProperties(region, snsEndpoint);
  }

  public record AwsProperties(String region, String snsEndpoint) {}
}
