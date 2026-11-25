package com.ai.chat.bot;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.chat.UserMessageReq;

@RestController
@RequestMapping("/api")
public class ChatController {

	private static final String CONVERSATION_ID = "single-user";

	private final ChatClient chatClient;

	public ChatController(ChatClient chatClient) {
		this.chatClient = chatClient;
	}

	@PostMapping("/chat")
	public ChatResponse chat(@RequestBody UserMessageReq request) {
		String response = chatClient.prompt()
				.advisors(advisors -> advisors.param(ChatMemory.CONVERSATION_ID, request.getConversationId()))
				.system("If it is a coding questions only reply in java code block, otherwise reply in plain text.")
				.user(request.getMessage())
				.call()
				.content();
		return new ChatResponse(response);
	}

	public record ChatRequest(UserMessageReq message) {
	}

	public record ChatResponse(String response) {
	}
}
