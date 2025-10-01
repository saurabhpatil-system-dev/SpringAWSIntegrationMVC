package com.example.aws.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * AWS configuration that exposes SDK clients as Spring beans.
 *
 * Region is resolved from property {@code aws.region} or environment variable {@code AWS_REGION}.
 * Credentials are resolved in this order:
 * 1) Static keys from properties {@code aws.accessKeyId}, {@code aws.secretAccessKey}, optional {@code aws.sessionToken}
 * 2) Default AWS credentials provider chain (env, profile, container, instance profile, etc.)
 */
@Configuration
public class AwsConfig {
	@Value("${aws.region:${AWS_REGION:us-east-1}}")
	private String awsRegion;

	@Value("${aws.accessKeyId:}")
	private String accessKeyId;

	@Value("${aws.secretAccessKey:}")
	private String secretAccessKey;

	@Value("${aws.sessionToken:}")
	private String sessionToken;

	/**
	 * Creates an {@link S3Client} configured with the resolved region and credentials.
	 *
	 * @return configured S3 client
	 */
	@Bean
	public S3Client s3Client() {
		AwsCredentialsProvider credentialsProvider = resolveCredentialsProvider();
		return S3Client.builder()
				.region(Region.of(awsRegion))
				.credentialsProvider(credentialsProvider)
				.build();
	}

	/**
	 * Resolves the AWS credentials provider. Uses static credentials if present, otherwise falls back
	 * to the default provider chain.
	 *
	 * @return credentials provider for AWS SDK
	 */
	private AwsCredentialsProvider resolveCredentialsProvider() {
		boolean hasStatic = accessKeyId != null && !accessKeyId.isEmpty()
				&& secretAccessKey != null && !secretAccessKey.isEmpty();
		if (hasStatic) {
			if (sessionToken != null && !sessionToken.isEmpty()) {
				return StaticCredentialsProvider.create(
						AwsSessionCredentials.create(accessKeyId, secretAccessKey, sessionToken)
				);
			} else {
				return StaticCredentialsProvider.create(
						AwsBasicCredentials.create(accessKeyId, secretAccessKey)
				);
			}
		}
		return DefaultCredentialsProvider.create();
	}
}
