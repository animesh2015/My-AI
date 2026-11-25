package com.ai.chat.bot;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class VectorDocumentControllerTest {

	private final MariaDbVectorIngestionService ingestionService =
			org.mockito.Mockito.mock(MariaDbVectorIngestionService.class);
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(new VectorDocumentController(ingestionService)).build();
	}

	@Test
	void addsDocumentAndReturnsId() throws Exception {
		when(ingestionService.add("Text to index", Map.of("source", "test"))).thenReturn("document-id");

		mockMvc.perform(post("/api/vector/documents")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"content":"Text to index","metadata":{"source":"test"}}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value("document-id"));

		verify(ingestionService).add("Text to index", Map.of("source", "test"));
	}

	@Test
	void rejectsBlankContent() throws Exception {
		mockMvc.perform(post("/api/vector/documents")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"content":" "}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("content must not be blank"));
	}
}
