package com.eventrag.toydomain.config;

import com.eventrag.toydomain.outbox.OutboxPublisherProperties;
import com.eventrag.toydomain.outbox.OutboxSqsProperties;
import java.net.URI;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sqs.SqsClient;

@Configuration
@EnableConfigurationProperties({OutboxPublisherProperties.class, OutboxSqsProperties.class})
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
  public SqsClient sqsClient(AwsProperties properties) {
    return SqsClient.builder()
        .region(Region.of(properties.region()))
        .credentialsProvider(
            StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
        .endpointOverride(URI.create(properties.sqsEndpoint()))
        .httpClient(UrlConnectionHttpClient.create())
        .build();
  }

  @Bean
  public AwsProperties awsProperties(org.springframework.core.env.Environment environment) {
    String region = environment.getProperty("app.aws.region", "us-east-1");
    String snsEndpoint = environment.getProperty("app.aws.sns.endpoint", "http://localhost:4566");
    String sqsEndpoint = environment.getProperty("app.aws.sqs.endpoint", "http://localhost:4566");
    return new AwsProperties(region, snsEndpoint, sqsEndpoint);
  }

  public record AwsProperties(String region, String snsEndpoint, String sqsEndpoint) {}
}
