package com.example.aws.web;

import com.example.aws.service.S3Service;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = S3Controller.class)
class S3ControllerTest {
	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private S3Service s3Service;

	@Test
	@DisplayName("GET /api/s3/buckets returns bucket list")
	void listBuckets_ok() throws Exception {
		Mockito.when(s3Service.listBuckets()).thenReturn(Arrays.asList("b1", "b2"));
		mockMvc.perform(get("/api/s3/buckets"))
				.andExpect(status().isOk())
				.andExpect(content().json("[\"b1\",\"b2\"]"));
	}

	@Test
	@DisplayName("POST /api/s3/upload uploads a file and returns key")
	void upload_ok() throws Exception {
		MockMultipartFile file = new MockMultipartFile("file", "hello.txt", MediaType.TEXT_PLAIN_VALUE, "hello".getBytes());
		Mockito.when(s3Service.upload(any(), any(), any())).thenReturn("hello.txt");
		mockMvc.perform(multipart("/api/s3/upload").file(file).param("key", "hello.txt"))
				.andExpect(status().isOk())
				.andExpect(content().string("hello.txt"));
	}

	@Test
	@DisplayName("GET /api/s3/download returns bytes")
	void download_ok() throws Exception {
		Mockito.when(s3Service.download(any(), any())).thenReturn("abc".getBytes());
		mockMvc.perform(get("/api/s3/download").param("key", "abc.txt"))
				.andExpect(status().isOk())
				.andExpect(header().string("Content-Disposition", "attachment; filename=abc.txt"))
				.andExpect(content().bytes("abc".getBytes()));
	}
}
