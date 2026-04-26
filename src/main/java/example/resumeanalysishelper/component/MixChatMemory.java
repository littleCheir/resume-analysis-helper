package example.resumeanalysishelper.component;

import example.resumeanalysishelper.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class MixChatMemory implements ChatMemory {

    private final JdbcChatMemoryRepository jdbcChatMemoryRepository;
    private final ChatClient chatClient; // 压缩模型客户端
    private final int maxToken;  // 最大Token数
    private final int maxRounds; // 最大轮数
    private final int windowSize; // 保留完整对话的轮数

    public MixChatMemory(
            JdbcChatMemoryRepository jdbcChatMemoryRepository,
            int maxToken,
            int maxRounds,
            ChatClient chatClient,
            int windowSize
    ) {
        this.jdbcChatMemoryRepository = jdbcChatMemoryRepository;
        this.maxToken = maxToken;
        this.maxRounds = maxRounds;
        this.chatClient = chatClient;
        this.windowSize = windowSize;
    }

    @Override
    @Transactional
    public void add(String conversationId, List<Message> messages) {
        // 取出聊天记录
        List<Message> chatMessages = jdbcChatMemoryRepository.findByConversationId(conversationId);
        // 将新的聊天记录添加到旧的聊天记录中
        chatMessages.addAll(messages);
        // 计算Token数
        int tokenCount = chatMessages.stream()
                .mapToInt(message -> TokenUtil.getTokenCount(message.getText()))
                .sum();
        // 计算轮数
        long roundsCount = chatMessages.stream()
                .filter(m -> m.getMessageType() == MessageType.USER)
                .count();
        log.info("Token数: {}, 轮数: {}", tokenCount, roundsCount);
        // 判断是否需要压缩(Token 优先、轮数兜底的增量压缩记忆管理策略)
        if (tokenCount > maxToken || roundsCount > maxRounds) {
            // 压缩聊天记录
            log.info("触发压缩");
            chatMessages = compressHistory(chatMessages);
        }

        jdbcChatMemoryRepository.deleteByConversationId(conversationId);
        jdbcChatMemoryRepository.saveAll(conversationId, chatMessages);

    }

    @Override
    public List<Message> get(String conversationId) {
        return jdbcChatMemoryRepository.findByConversationId(conversationId);
    }

    @Override
    public void clear(String conversationId) {
        jdbcChatMemoryRepository.deleteByConversationId(conversationId);
    }

    /**
     * 压缩聊天记录
     *
     * @param chatMessages
     */
    private List<Message> compressHistory(List<Message> chatMessages) {
        // 取出之前压缩过的聊天记录
        String historyCompress = chatMessages.stream()
                .filter(m -> m.getMessageType() == MessageType.SYSTEM)
                .findFirst()
                .map(Message::getText)
                .orElse(null);

        List<Message> olderMessages = chatMessages;
        List<Message> newerMessages = chatMessages;
        // 判断轮数是否超出窗口限制
        // 超出
        if (chatMessages.size() > windowSize * 2) {
            // 取出要压缩的聊天记录
            olderMessages = chatMessages.subList(0, chatMessages.size() - (windowSize * 2));

            // 取出最近的聊天记录
            newerMessages = chatMessages.subList(chatMessages.size() - (windowSize * 2), chatMessages.size());
        }

        // 将消息列表格式化为文本
        String olderMessagesContent = olderMessages.stream()
                .map(m -> m.getMessageType() + ": " + m.getText())
                .collect(Collectors.joining("\n"));

        // 构建提示词
        String prompt = "你是一个对话摘要助手。下面是已有的历史摘要和一段新的对话内容。请将新对话的关键信息融入已有摘要，输出一段不超过300字的新摘要。不要遗漏用户偏好、重要事实和决策。\n\n已有摘要：\n"
                + historyCompress
                + "\n\n新对话：\n"
                + olderMessagesContent;

        // 压缩
        String summery = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        log.info("压缩结果: {}", summery);

        if (summery == null) {
            throw new BusinessException("压缩失败");
        }

        // 构建只包括压缩结果与最近几轮信息的聊天记录
        List<Message> compressMessages = new ArrayList<>();
        compressMessages.add(new SystemMessage(summery));
        // 如果轮数超出窗口限制，则只保留最近的几轮信息
        if (chatMessages.size() > windowSize * 2) {
            compressMessages.addAll(newerMessages);
        }

        return compressMessages;
    }

}
