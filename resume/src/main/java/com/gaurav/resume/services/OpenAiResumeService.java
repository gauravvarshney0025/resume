package com.gaurav.resume.services;

import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatCompletionResult;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.service.OpenAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OpenAiResumeService {

    private final OpenAiService openAiService;

    @Value("${openai.model}")
    private String model;

    public String generateOptimizedResume(String prompt) {

        ChatMessage systemMessage = new ChatMessage(
                ChatMessageRole.SYSTEM.value(),
                "You are an expert ATS resume writer."
        );

        ChatMessage userMessage = new ChatMessage(
                ChatMessageRole.USER.value(),
                prompt
        );

        ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model(model)
                .messages(List.of(systemMessage, userMessage))
                .temperature(0.2)   // LOW for professional output
                .maxTokens(1200)
                .build();

        ChatCompletionResult result = openAiService.createChatCompletion(request);

        return result.getChoices()
                .get(0)
                .getMessage()
                .getContent();
    }
}
