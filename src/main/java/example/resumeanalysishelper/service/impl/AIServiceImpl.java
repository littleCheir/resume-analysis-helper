package example.resumeanalysishelper.service.impl;

import com.alibaba.fastjson.JSON;
import example.resumeanalysishelper.pojo.entity.AnalysisReport;
import example.resumeanalysishelper.service.IAIService;
import example.resumeanalysishelper.service.IAnalysisReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@Slf4j
public class AIServiceImpl implements IAIService {

    private final ChatClient chatClient;
    private final PromptTemplate userPromptTemplate;
    private final IAnalysisReportService analysisReportService;

    public AIServiceImpl(ChatClient chatClient,
                         ResourceLoader resourceLoader,
                         IAnalysisReportService analysisReportService) {
        this.chatClient = chatClient;
        // 加载外部文件为用户提示词
        this.userPromptTemplate = new PromptTemplate(
                resourceLoader.getResource("classpath:static/UserPrompt.st")
        );
        this.analysisReportService = analysisReportService;
    }

    /**
     * 调用AI分析简历
     * @param resumeText
     * @param id
     * @return
     */
    @Override
    public void query(String resumeText, String id) {
        log.info("开始调用AI分析简历{}", id);

        // 加载用户提示词，并为占位符填充参数
        Map<String, Object> variables = Map.of("resumeText", resumeText);
        String userPrompt = userPromptTemplate.render(variables);

        try {
            String analysis = chatClient.prompt()
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, id))
                    .user(userPrompt)
                    .call()
                    .content();

            // 将响应结果保存转换为AnalysisReport对象，并保存到数据库中
            AnalysisReport analysisReport = JSON.parseObject(analysis, AnalysisReport.class);
            analysisReport.setCreatedTime(LocalDateTime.now());
            analysisReport.setResumeId(id);
            analysisReport.setId("an-" + id);
            analysisReport.setFullReportText(analysis);
            analysisReportService.save(analysisReport);
        } catch (Exception e) {
            log.error("调用AI分析简历失败", e);
        }
    }


}
