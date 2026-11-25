package com.ai.chat.bot;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vector")
public class VectorDocumentController {

	private final MariaDbVectorIngestionService ingestionService;

	public VectorDocumentController(MariaDbVectorIngestionService ingestionService) {
		this.ingestionService = ingestionService;
	}

	@PostMapping("/documents")
	public ResponseEntity<?> addDocument(@RequestBody VectorDocumentRequest request) {
		if (request.content() == null || request.content().isBlank()) {
			return ResponseEntity.badRequest().body(new ErrorResponse("content must not be blank"));
		}

		String id = ingestionService.add(request.content(), request.metadata());
		return ResponseEntity.status(HttpStatus.CREATED).body(new VectorDocumentResponse(id));
	}

	public record VectorDocumentRequest(String content, Map<String, Object> metadata) {
	}

	public record VectorDocumentResponse(String id) {
	}

	public record ErrorResponse(String error) {
	}
}
