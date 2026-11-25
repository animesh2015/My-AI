package com.ai.chat.bot;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class MariaDbVectorIngestionService {

	private final VectorStore vectorStore;

	public MariaDbVectorIngestionService(VectorStore vectorStore) {
		this.vectorStore = vectorStore;
	}

	public String add(String content, Map<String, Object> metadata) {
		if (content == null || content.isBlank()) {
			throw new IllegalArgumentException("Document content must not be blank");
		}

		String id = UUID.randomUUID().toString();
		Document document = Document.builder()
				.id(id)
				.text(content)
				.metadata(metadata == null ? Map.of() : metadata)
				.build();
		vectorStore.add(List.of(document));
		return id;
	}
}
