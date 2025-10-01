package com.example.aws.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(NoSuchKeyException.class)
	public ResponseEntity<Map<String, Object>> handleNoSuchKey(NoSuchKeyException ex, HttpServletRequest request) {
		return build(HttpStatus.NOT_FOUND, "S3 key not found", ex.getMessage(), request.getRequestURI());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException ex, HttpServletRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Bad request", ex.getMessage(), request.getRequestURI());
	}

	@ExceptionHandler(S3Exception.class)
	public ResponseEntity<Map<String, Object>> handleS3(S3Exception ex, HttpServletRequest request) {
		HttpStatus status = HttpStatus.resolve(ex.statusCode());
		if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;
		return build(status, "S3 error", ex.awsErrorDetails() != null ? ex.awsErrorDetails().errorMessage() : ex.getMessage(), request.getRequestURI());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex, HttpServletRequest request) {
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", ex.getMessage(), request.getRequestURI());
	}

	private ResponseEntity<Map<String, Object>> build(HttpStatus status, String error, String message, String path) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("timestamp", Instant.now().toString());
		body.put("status", status.value());
		body.put("error", error);
		body.put("message", message);
		body.put("path", path);
		return ResponseEntity.status(status).body(body);
	}
}
