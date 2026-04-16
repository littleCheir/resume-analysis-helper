package example.resumeanalysishelper.controller;

import example.resumeanalysishelper.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
@Tag(name = "调用ai接口", description = "调用ai接口")
public class Query {

    private final ChatClient chatClient;

    public Query(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/query")
    @Operation(summary = "查询")
    public Result<String> query(String userPrompt, Integer id) {
        System.out.println("query");
        return Result.success(chatClient.prompt()
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, id))
                .user(userPrompt)
                .call()
                .content());
    }

}
