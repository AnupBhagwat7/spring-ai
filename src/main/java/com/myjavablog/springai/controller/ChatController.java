package com.myjavablog.springai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ChatController {

    private final ChatClient chatClient;

    @Value("classpath:prompts/celebrity-prompt.st")
    private Resource celebrityPrompt;

    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/chat/{message}")
    public String chat(@PathVariable String message) {

        return chatClient
                .prompt(message)
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();
    }

    @GetMapping("/celebrity/{name}")
    public String getCelebrityDetails(@PathVariable String name) {

        PromptTemplate promptTemplate = new PromptTemplate(celebrityPrompt);

        Prompt prompt = promptTemplate.create(
                Map.of("name", name)
        );

        return chatClient
                .prompt(prompt)
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();
    }

    @GetMapping("/sports/{name}")
    public String getSportsDetails(@PathVariable String name) {

        String message = """
                List the details of the sports %s
                along with their rules and regulations.
                Show the details in readable format.
                """;

        String systemMsg = """
                You are a helpful assistant that helps users
                find information about various sports.
                If someone asks information about a sports you do not know,
                politely inform them that you do not have any information
                """;

        UserMessage userMessage = new UserMessage(String.format(message, name));

        SystemMessage systemMessage = new SystemMessage(systemMsg);

        Prompt prompt = new Prompt(List.of(systemMessage, userMessage));

        return chatClient
                .prompt(prompt)
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();
    }
}