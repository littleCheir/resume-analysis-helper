package example.resumeanalysishelper.config;

import com.alibaba.cloud.ai.dashscope.spec.DashScopeModel;
import example.resumeanalysishelper.tools.DateTimeTool;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.VectorStoreRetriever;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ResourceLoader;

@Configuration
@RequiredArgsConstructor
public class ChatClientConfiguration {

    private final JdbcChatMemoryRepository jdbcChatMemoryRepository;
    private final PgVectorStore pgVectorStore;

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
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(jdbcChatMemoryRepository)
                .maxMessages(10) // 数据库中最多保存10条对话
                .build();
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
