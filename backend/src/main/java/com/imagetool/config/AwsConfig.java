package com.imagetool.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClientBuilder;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;

import java.net.URI;

/** AWS clients, only created when the "aws" profile is active. */
@Configuration
@Profile("aws")
public class AwsConfig {

    @Bean
    public S3Client s3Client(AppProperties props) {
        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(props.aws().region()))
                .credentialsProvider(DefaultCredentialsProvider.create());
        if (hasEndpoint(props)) {
            builder.endpointOverride(URI.create(props.aws().endpoint())).forcePathStyle(true);
        }
        return builder.build();
    }

    @Bean
    public DynamoDbClient dynamoDbClient(AppProperties props) {
        DynamoDbClientBuilder builder = DynamoDbClient.builder()
                .region(Region.of(props.aws().region()))
                .credentialsProvider(DefaultCredentialsProvider.create());
        if (hasEndpoint(props)) builder.endpointOverride(URI.create(props.aws().endpoint()));
        return builder.build();
    }

    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient(DynamoDbClient client) {
        return DynamoDbEnhancedClient.builder().dynamoDbClient(client).build();
    }

    private static boolean hasEndpoint(AppProperties props) {
        return props.aws().endpoint() != null && !props.aws().endpoint().isBlank();
    }
}
