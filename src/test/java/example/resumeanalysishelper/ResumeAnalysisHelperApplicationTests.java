package example.resumeanalysishelper;

import com.alibaba.fastjson.JSON;
import example.resumeanalysishelper.constant.RedisConstant;
import example.resumeanalysishelper.pojo.entity.AnalysisReport;
import example.resumeanalysishelper.service.IAnalysisReportService;
import example.resumeanalysishelper.component.FileParseService;
import example.resumeanalysishelper.tools.DateTimeTool;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@SpringBootTest
class ResumeAnalysisHelperApplicationTests {

    @Autowired
    private ChatClient chatClient;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private IAnalysisReportService analysisReportService;
    @Autowired
    private PgVectorStore pgVectorStore;
    @Autowired
    private FileParseService fileParseService;
    @Autowired
    private VectorStoreDocumentRetriever vectorStoreDocumentRetriever;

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

    @Test
    void testConvertPDF() throws IOException {
/*        // 加载文件
        ClassPathResource resource = new ClassPathResource("resume/test.pdf");
        MultipartFile multipartFile = new MockMultipartFile(
                "test.pdf",
                resource.getFilename(),
                "application/pdf",
                resource.getInputStream()
        );
        List<Document> docs = fileParseService.getDocsFromPdf(multipartFile);
        // 写入向量数据库，会自动调用向量模型，生成向量，然后存入向量数据库中
        pgVectorStore.add(docs);*/
        // 检索向量数据库，返回结果
        List<Document> documents = vectorStoreDocumentRetriever.retrieve(new Query("帮我返回案例十"));

        for (Document document : documents) {
            System.out.println(document.getId());
            System.out.println(document.getScore());
            System.out.println(document.getText());
        }
    }

    @Test
    void testConvertMD() throws IOException {
        // 加载文件
        ClassPathResource resource = new ClassPathResource("resume/95.md");
        MultipartFile multipartFile = new MockMultipartFile(
                "95.md",
                resource.getFilename(),
                "application/md",
                resource.getInputStream()
        );
        Document docs = fileParseService.getDocsFromMD(multipartFile, "test.md");
        System.out.println(docs.getText());
        pgVectorStore.add(List.of(docs));
    }

    @Test
    void testFunctionCalling() {
        // 第一轮
        String response1 = chatClient.prompt()
                .user("帮我查一下java后端职位的要求")
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, 23))
                .call()
                .content();

        System.out.println("AI: " + response1);
    }

    @Test
    void testMemoryInPostGre() {
        String response1 = chatClient.prompt()
                .user("那再加2呢")
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, 25))
                .call()
                .content();
        System.out.println("AI: " + response1);
    }

    @Test
    void testResumeMemory() {
        String response1 = chatClient.prompt()
                .user("简历中我叫什么名字？")
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, "2026-04-23_43727ea7ea4e40f6ac608e6ad7c5ebf9_test.md"))
                .call()
                .content();
        System.out.println("AI: " + response1);
    }

}
