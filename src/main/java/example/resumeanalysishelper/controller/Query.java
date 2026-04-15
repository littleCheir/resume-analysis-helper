package example.resumeanalysishelper.controller;

import example.resumeanalysishelper.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
@Tag(name = "调用ai接口", description = "调用ai接口")
public class Query {

    private final ChatClient chatClient;

    public Query(ChatClient.Builder chatClient) {
        this.chatClient = chatClient.build();
    }

    @GetMapping("/query")
    @Operation(summary = "查询")
    public Result<String> query(String userPrompt) {
        System.out.println("query");
        return Result.success(chatClient.prompt()
                .user(userPrompt)
                .call()
                .content());
    }

}
