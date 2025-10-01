package com.example.aws.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloController {
	@GetMapping("/health")
	public ResponseEntity<String> health() {
		return ResponseEntity.ok("OK");
	}

	@GetMapping("/hello")
	public ResponseEntity<String> hello(@RequestParam(name = "name", defaultValue = "World") String name) {
		return ResponseEntity.ok("Hello, " + name + "!");
	}
}
