package com.myjavablog.springai.controller;

import com.myjavablog.springai.model.Achievement;
import com.myjavablog.springai.model.Player;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class PlayerController {

    private final ChatClient chatClient;

    public PlayerController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/player/{name}")
    public List<Player> getPlayerAchievements(@PathVariable String name) {

        BeanOutputConverter<List<Player>> converter = new BeanOutputConverter<>(new ParameterizedTypeReference<List<Player>>() {
        });

        String message = """
                Generate the list of career achievements for sportsperson {sports}.
                Include player as a key and his achievements as values.
                {format}
                """;

        PromptTemplate promptTemplate = new PromptTemplate(message);

        Prompt prompt = promptTemplate.create(
                Map.of("sports", name, "format", converter.getFormat())
        );

        /*return chatClient
                .prompt(prompt)
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();*/


        Generation result = chatClient
                .prompt(prompt)
                .call()
                .chatResponse()
                .getResult();

        return converter.convert(result.getOutput().getText());
    }

    @GetMapping("/player/{name}/achievements")
    public List<Achievement> getAchievements(@PathVariable String name) {

        String message = """
                Generate the list of career achievements for sportsperson {name}.
                """;
        PromptTemplate promptTemplate = new PromptTemplate(message);

        Prompt prompt = promptTemplate.create(
                Map.of("name", name)
        );

        return chatClient
                .prompt(prompt)
                .call()
                .entity(new ParameterizedTypeReference<List<Achievement>>() {
                });

    }

}
