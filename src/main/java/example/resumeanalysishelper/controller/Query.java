package example.resumeanalysishelper.controller;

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
    public String query(String userPrompt) {
        System.out.println("query");
        return chatClient.prompt()
                .user(userPrompt)
                .call()
                .content();
    }

}
