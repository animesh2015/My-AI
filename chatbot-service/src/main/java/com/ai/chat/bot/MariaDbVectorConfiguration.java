package com.ai.chat.bot;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.mariadb.MariaDBVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class MariaDbVectorConfiguration {

	@Bean
	VectorStore mariaDbVectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
		return MariaDBVectorStore.builder(jdbcTemplate, embeddingModel)
				.vectorTableName("docker_vector_store")
				.dimensions(768)
				.initializeSchema(true)
				.build();
	}
}
