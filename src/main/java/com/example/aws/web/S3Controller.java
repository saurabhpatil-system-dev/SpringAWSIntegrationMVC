package com.example.aws.web;

import com.example.aws.service.S3Service;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * REST endpoints for interacting with S3: list buckets, upload files, and download objects.
 */
@RestController
@RequestMapping("/api/s3")
public class S3Controller {
	private final S3Service s3Service;

	public S3Controller(S3Service s3Service) {
		this.s3Service = s3Service;
	}

	/**
	 * Lists accessible buckets.
	 * @return list of bucket names
	 */
	@GetMapping("/buckets")
	public List<String> listBuckets() {
		return s3Service.listBuckets();
	}

	/**
	 * Uploads a file to S3.
	 * @param bucket optional bucket (falls back to S3_BUCKET config)
	 * @param key optional key (defaults to file name)
	 * @param file multipart file
	 * @return stored key
	 */
	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<String> upload(@RequestParam(name = "bucket", required = false) String bucket,
	                                    @RequestParam(name = "key", required = false) String key,
	                                    @RequestParam(name = "file") MultipartFile file) throws IOException {
		String storedKey = s3Service.upload(bucket, key, file);
		return ResponseEntity.ok(storedKey);
	}

	/**
	 * Downloads an object from S3.
	 * @param bucket optional bucket (falls back to S3_BUCKET config)
	 * @param key required object key
	 * @return file bytes with content-disposition header
	 */
	@GetMapping("/download")
	public ResponseEntity<byte[]> download(@RequestParam(name = "bucket", required = false) String bucket,
	                                      @RequestParam(name = "key") String key) {
		byte[] data = s3Service.download(bucket, key);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + key)
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.body(data);
	}
}
