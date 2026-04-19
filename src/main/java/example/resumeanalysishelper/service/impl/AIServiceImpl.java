package example.resumeanalysishelper.service.impl;

import example.resumeanalysishelper.service.IAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class AIServiceImpl implements IAIService {

    private final ChatClient chatClient;
    private final PromptTemplate userPromptTemplate;

    public AIServiceImpl(ChatClient chatClient,
                         ResourceLoader resourceLoader) {
        this.chatClient = chatClient;
        // 加载外部文件为用户提示词
        this.userPromptTemplate = new PromptTemplate(
                resourceLoader.getResource("classpath:static/UserPrompt.st")
        );
    }

    @Override
    public String query(String resumeText, String id) {
        log.info("开始调用AI分析简历{}", id);

        // 加载用户提示词，并为占位符填充参数
        Map<String, Object> variables = Map.of("resumeText", resumeText);
        String userPrompt = userPromptTemplate.render(variables);

        return chatClient.prompt()
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, id))
                .user(userPrompt)
                .call()
                .content();
    }

}
