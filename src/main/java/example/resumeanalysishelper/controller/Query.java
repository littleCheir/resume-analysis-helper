package example.resumeanalysishelper.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class Query {

    private final ChatClient chatClient;

    public Query(ChatClient.Builder chatClient) {
        this.chatClient = chatClient.build();
    }

    @GetMapping("/query")
    public String query() {
        System.out.println("query");
        return chatClient.prompt()
                .user("你好，请简要介绍一下你自己，50字以内")
                .call()
                .content();
    }

}
