package com.myjavablog.springai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.MimeType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1")
public class ImageController {


    private final ChatModel chatModel;

    private final ImageModel imageModel;

    public ImageController(ChatModel chatModel, ImageModel imageModel) {
        this.chatModel = chatModel;
        this.imageModel = imageModel;
    }

    @GetMapping("image-to-text")
    public String summarizeImage() {

        return ChatClient.create(chatModel)
                .prompt()
                .user(
                        promptUserSpec -> promptUserSpec.text("Summarize this image for me")
                                .media(MimeType.valueOf("image/png"), new ClassPathResource("image/DUCK.png"))
                ).call()
                .content();
    }


    @GetMapping("text-to-image/{prompt}")
    public String generateImage(@PathVariable String prompt) {

        return imageModel.call(
                new ImagePrompt(prompt,
                        OpenAiImageOptions.builder()
                                .N(1)
                                .quality("hd")
                                .width(1024)
                                .height(1024)
                                .build()
                )
        ).getResult().getOutput().getUrl();
    }
}
