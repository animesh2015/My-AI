package com.ai.chat.bot;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;

import reactor.core.publisher.Flux;

public class TokenUsagePrintAdvisor implements CallAdvisor, StreamAdvisor {

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
		ChatClientResponse response = chain.nextCall(request);
		printUsage(response);
		return response;
	}

	@Override
	public Flux<ChatClientResponse> adviseStream(ChatClientRequest request, StreamAdvisorChain chain) {
		return chain.nextStream(request).doOnNext(this::printUsage);
	}

	private void printUsage(ChatClientResponse response) {
		ChatResponse chatResponse = response.chatResponse();
		if (chatResponse == null) {
			return;
		}

		Usage usage = chatResponse.getMetadata().getUsage();
		System.out.printf(
				"Token usage - prompt: %d, completion: %d, total: %d%n",
				usage.getPromptTokens(),
				usage.getCompletionTokens(),
				usage.getTotalTokens());
	}

	@Override
	public String getName() {
		return "TokenUsagePrintAdvisor";
	}

	@Override
	public int getOrder() {
		return 0;
	}
}
