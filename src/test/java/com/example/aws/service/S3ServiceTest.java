package com.example.aws.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class S3ServiceTest {
	private S3Client s3Client;
	private S3Service s3Service;

	@BeforeEach
	void setup() {
		s3Client = Mockito.mock(S3Client.class);
		s3Service = new S3Service(s3Client);
	}

	@Test
	@DisplayName("listBuckets returns names")
	void listBuckets_ok() {
		ListBucketsResponse resp = ListBucketsResponse.builder()
				.buckets(Bucket.builder().name("b1").build())
				.build();
		when(s3Client.listBuckets()).thenReturn(resp);
		assertThat(s3Service.listBuckets()).containsExactly("b1");
	}

	@Test
	@DisplayName("upload without bucket and without S3_BUCKET throws")
	void upload_missing_bucket_throws() {
		MockMultipartFile file = new MockMultipartFile("file", "a.txt", "text/plain", new byte[]{1});
		assertThrows(IllegalArgumentException.class, () -> s3Service.upload(null, null, file));
	}

	@Test
	@DisplayName("download without bucket and without S3_BUCKET throws")
	void download_missing_bucket_throws() {
		assertThrows(IllegalArgumentException.class, () -> s3Service.download(null, "a.txt"));
	}

	@Test
	@DisplayName("upload sends PutObject to S3")
	void upload_ok() throws IOException, NoSuchFieldException, IllegalAccessException {
		// simulate default bucket via reflection for test purpose
		var defaultBucketField = S3Service.class.getDeclaredField("defaultBucket");
		defaultBucketField.setAccessible(true);
		defaultBucketField.set(s3Service, "b1");

		MockMultipartFile file = new MockMultipartFile("file", "a.txt", "text/plain", "hi".getBytes());
		when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class))).thenReturn(PutObjectResponse.builder().build());

		s3Service.upload(null, null, file);

		ArgumentCaptor<PutObjectRequest> captor = ArgumentCaptor.forClass(PutObjectRequest.class);
		verify(s3Client, times(1)).putObject(captor.capture(), any(RequestBody.class));
		assertThat(captor.getValue().bucket()).isEqualTo("b1");
		assertThat(captor.getValue().key()).isEqualTo("a.txt");
	}
}
