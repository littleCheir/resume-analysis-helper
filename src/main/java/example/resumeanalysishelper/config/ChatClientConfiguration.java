package example.resumeanalysishelper.config;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import example.resumeanalysishelper.component.MixChatMemory;
import example.resumeanalysishelper.tools.DateTimeTool;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class ChatClientConfiguration {

    private final JdbcChatMemoryRepository jdbcChatMemoryRepository;
    private final PgVectorStore pgVectorStore;
    @Value("${spring.ai.dashscope.summery.options.model}")
    private String summeryModel;

    @Bean(name="summeryChatClient")
    public ChatClient summeryChatClient(ChatClient.Builder builder) {
        return builder
                .defaultOptions(DashScopeChatOptions.builder()
                        .model(summeryModel) // 总结模型
                        .build())
                .build();
    }

    @Bean
    public VectorStoreDocumentRetriever vectorStoreDocumentRetriever() {
        return VectorStoreDocumentRetriever.builder()
                .vectorStore(pgVectorStore)
                // todo 测试与修改相似度阈值
                .similarityThreshold(0.7) // 设置相似度阈值
                .topK(1) // 返回相关性最高的结果
                .build();
    }

    /**
     * 创建ChatMemory，用于保存对话历史
     * @return
     */
    @Bean
    public ChatMemory chatMemory(@Qualifier("summeryChatClient") ChatClient summeryChatClient) {
        return new MixChatMemory(
                jdbcChatMemoryRepository,
                500,
                20,
                summeryChatClient,
                10
        );
    }

    /**
     * 创建ChatClient，用于与模型进行交互
     * @param builder
     * @param chatMemory
     * @return
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return builder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build() // 会话记录
                )
                .defaultTools(new DateTimeTool())
                .build();
    }

}
