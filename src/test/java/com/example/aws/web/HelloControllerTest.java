package com.example.aws.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = HelloController.class)
class HelloControllerTest {
	@Autowired
	private MockMvc mockMvc;

	@Test
	@DisplayName("GET /api/health returns 200 OK")
	void health_ok() throws Exception {
		mockMvc.perform(get("/api/health"))
				.andExpect(status().isOk())
				.andExpect(content().string("OK"));
	}

	@Test
	@DisplayName("GET /api/hello returns greeting with default name")
	void hello_default() throws Exception {
		mockMvc.perform(get("/api/hello"))
				.andExpect(status().isOk())
				.andExpect(content().string("Hello, World!"));
	}

	@Test
	@DisplayName("GET /api/hello?name=Alice returns greeting")
	void hello_with_name() throws Exception {
		mockMvc.perform(get("/api/hello").param("name", "Alice"))
				.andExpect(status().isOk())
				.andExpect(content().string("Hello, Alice!"));
	}
}
