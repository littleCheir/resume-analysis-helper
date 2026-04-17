package example.resumeanalysishelper;

import example.resumeanalysishelper.constant.RedisConstant;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Map;

@SpringBootTest
class ResumeAnalysisHelperApplicationTests {

    @Autowired
    private ChatClient chatClient;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void contextLoads() {
        // 第一轮
        String response1 = chatClient.prompt()
                .user("我叫张三，是一名Java开发工程师。")
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, 11))
                .call()
                .content();

        System.out.println("【第一轮】AI: " + response1);

        // 第二轮
        String response2 = chatClient.prompt()
                .user("请问我叫什么名字？")
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, 11))
                .call()
                .content();

        System.out.println("【第二轮】AI: " + response2);
    }

    @Test
    void testRedis() {
        // 1. 验证能否立即读出
        stringRedisTemplate.opsForStream().add(RedisConstant.STREAM_KEY,
                Map.of("resume_id", "Test"));
    }

}
