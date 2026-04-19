package example.resumeanalysishelper;

import com.alibaba.fastjson.JSON;
import example.resumeanalysishelper.constant.RedisConstant;
import example.resumeanalysishelper.pojo.entity.AnalysisReport;
import example.resumeanalysishelper.service.IAnalysisReportService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.LocalDateTime;
import java.util.Map;

@SpringBootTest
class ResumeAnalysisHelperApplicationTests {

    @Autowired
    private ChatClient chatClient;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private IAnalysisReportService analysisReportService;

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

    @Test
    void testConvert() {
        String a = """
                {
                  "overallScore": 98,
                  "projectDepth": 40,
                  "skillMatch": 20,
                  "content": 20,
                  "nameScore": 20,
                  "issuesJson": "[{\\"type\\":\\"noun_stacking\\",\\"location\\":\\"专业技能\\",\\"original_text\\":\\"熟悉SpringBoot、MyBatis、Redis、Docker\\",\\"suggestion\\":\\"建议将技术名词按熟练度分级\\"}]",
                  "suggestionsJson": ["在专业技能部分可进一步细化技术掌握程度，如区分\\"熟练掌握\\"与\\"了解\\"","项目经历中可进一步突出个人思考过程"]
                }
                """;
        // 将响应结果保存转换为AnalysisReport对象，并保存到数据库中
        AnalysisReport analysisReport = JSON.parseObject(a, AnalysisReport.class);
        analysisReport.setCreatedTime(LocalDateTime.now());
        analysisReport.setResumeId("Test");
        analysisReport.setId("an-" + "Test");
        analysisReport.setFullReportText(a);
        analysisReportService.save(analysisReport);
    }

}
