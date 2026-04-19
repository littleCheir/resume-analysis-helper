package example.resumeanalysishelper.config;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ResourceLoader;

@Configuration
public class ChatClientConfiguration {

    private final PromptTemplate systemPromptTemplate;

    public ChatClientConfiguration(ResourceLoader resourceLoader) {
        // 加载系统提示词
        // todo 加入检索出来的简历
        this.systemPromptTemplate = new PromptTemplate(
                resourceLoader.getResource("classpath:static/SystemPrompt.st")
        );
    }

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(5)
                .build();
    }

    @Bean
    @Primary  // 必须加，让全局默认使用这个Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        // 加载系统提示词
        String systemPrompt = systemPromptTemplate.render();
        return builder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultSystem(systemPrompt)
                .build();
    }

}
