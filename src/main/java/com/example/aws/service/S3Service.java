package com.example.aws.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for AWS S3 operations such as listing buckets, uploading and downloading objects.
 */
@Service
public class S3Service {
	private final S3Client s3Client;

	@Value("${S3_BUCKET:}")
	private String defaultBucket;

	public S3Service(S3Client s3Client) {
		this.s3Client = s3Client;
	}

	/**
	 * Lists all S3 buckets visible to the current credentials.
	 *
	 * @return list of bucket names
	 */
	public List<String> listBuckets() {
		ListBucketsResponse response = s3Client.listBuckets();
		return response.buckets().stream().map(Bucket::name).collect(Collectors.toList());
	}

	/**
	 * Uploads a file to S3.
	 *
	 * If {@code bucket} is null or empty, falls back to {@code S3_BUCKET} configuration.
	 * If {@code key} is null or empty, uses the file's original filename.
	 *
	 * @param bucket optional bucket name
	 * @param key    optional object key
	 * @param file   multipart file content
	 * @return stored object key
	 * @throws IOException when reading the multipart file fails
	 */
	public String upload(String bucket, String key, MultipartFile file) throws IOException {
		String resolvedBucket = bucket == null || bucket.isEmpty() ? defaultBucket : bucket;
		if (resolvedBucket == null || resolvedBucket.isEmpty()) {
			throw new IllegalArgumentException("Bucket must be provided via param or S3_BUCKET env");
		}
		if (key == null || key.isEmpty()) {
			key = file.getOriginalFilename();
		}
		PutObjectRequest req = PutObjectRequest.builder()
				.bucket(resolvedBucket)
				.key(key)
				.contentType(file.getContentType())
				.build();
		s3Client.putObject(req, RequestBody.fromBytes(file.getBytes()));
		return key;
	}

	/**
	 * Downloads an object from S3 and returns its bytes.
	 *
	 * If {@code bucket} is null or empty, falls back to {@code S3_BUCKET} configuration.
	 *
	 * @param bucket optional bucket name
	 * @param key    required object key
	 * @return object data as byte array
	 */
	public byte[] download(String bucket, String key) {
		String resolvedBucket = bucket == null || bucket.isEmpty() ? defaultBucket : bucket;
		if (resolvedBucket == null || resolvedBucket.isEmpty()) {
			throw new IllegalArgumentException("Bucket must be provided via param or S3_BUCKET env");
		}
		GetObjectRequest req = GetObjectRequest.builder()
				.bucket(resolvedBucket)
				.key(key)
				.build();
		return s3Client.getObjectAsBytes(req).asByteArray();
	}
}
