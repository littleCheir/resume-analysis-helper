package example.resumeanalysishelper.service.impl;

import example.resumeanalysishelper.common.exception.BusinessException;
import example.resumeanalysishelper.component.FileParseService;
import example.resumeanalysishelper.constant.FileConstant;
import example.resumeanalysishelper.constant.FileStatus;
import example.resumeanalysishelper.pojo.entity.AnalysisReport;
import example.resumeanalysishelper.pojo.entity.Resume;
import example.resumeanalysishelper.redis.RedisStreamProducer;
import example.resumeanalysishelper.pojo.result.Result;
import example.resumeanalysishelper.service.IFileService;
import example.resumeanalysishelper.service.IResumeService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.File;
import java.net.MalformedURLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements IFileService {

    // 允许的文件类型
    private final String ALLOW_FILE_FORMAT = ".md";
    // 时间格式
    private final SimpleDateFormat DATA_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    private final IResumeService resumeService;
    private final RedisStreamProducer redisStreamProducer;
    private final FileParseService fileParseService;
    private final PgVectorStore pgVectorStore;
    private final ChatClient chatClient;
    private final AnalysisReportServiceImpl analysisReportServiceImpl;

    @Override
    public Result<String> upload(MultipartFile file) {
        // 判断文件是否为空
        if (file == null) {
            return Result.error("文件不能为空");
        }
        // 限定文件类型
        // todo 拓展文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(ALLOW_FILE_FORMAT)) {
            return Result.error("请上传md文件");
        }
        // 构建文件
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String fileName = DATA_FORMAT.format(new Date()) + "_" + uuid + "_" + originalFilename;
        // todo 将文件路径改为相对路径
        File newFile = new File("D:\\program\\idea\\resume-analysis-helper\\src\\main\\resources\\resume\\" + fileName);
        //解析文档
        Document documents = fileParseService.getDocsFromMD(file, fileName);
        // 获取用户简历内容
        String content = documents.getFormattedContent();
        // 构建resume对象
        Resume resume = Resume.builder()
                .id(fileName)
                .originalFilename(originalFilename)
                .filePath(newFile.getAbsolutePath())
                .content(content)
                .createdTime(LocalDateTime.now())
                .updatedTime(LocalDateTime.now())
                .status(FileStatus.PENDING)
                .build();// 待处理
        try {
            // 将文件保存在本地
            file.transferTo(newFile);
            // 数据库中插入resume
            resumeService.save(resume);
            // 将任务添加到队列中，然后直接返回resume的id，让前端轮询查询结果
            Map<String, String> taskMap = Map.of(
                    "resumeId", resume.getId(),
                    "resumeContent", content
            );
            redisStreamProducer.addTaskToQueue(taskMap);

            return Result.success(resume.getId());
        } catch (Exception e) {
            log.error("文件保存失败", e);
            // 补偿删除：删除已保存的文件（如果存在）
            if (newFile.exists()) {
                boolean delete = newFile.delete();
                if (!delete) {
                    // todo 删除失败的处理
                    throw new RuntimeException("文件删除失败");
                }
            }
            // 删除已插入的数据库记录
            String resumeId = resume.getId();
            if (resumeId != null) {
                resumeService.removeById(resumeId);  // 尝试删除记录
            }
            log.info("删除文件的所有记录");
            throw new BusinessException("文件保存失败");
        }
    }

    /**
     * 与简历进行对话
     * @param resumeId
     * @param userQuestion
     * @return
     */
    @Override
    public Flux<String> chatWithResume(String resumeId, String userQuestion) {
        try {
            // 获取简历与分析报告
            String resumeContent = resumeService.getById(resumeId).getContent();
            String reportText = analysisReportServiceImpl.getById(FileConstant.ANALYSIS_REPORT_PROFIT + resumeId).getFullReportText();
            Map<String, Object> resumeMap = Map.of(
                    "resumeText", resumeContent,
                    "reportText", reportText
            );
            // 创建系统提示
            String defaultSystemPrompt = PromptTemplate.builder()
                    .resource(new UrlResource("classpath:static/DefaultSystemPrompt.st"))
                    .build()
                    .render(resumeMap);
            // 调用AI
            return chatClient.prompt()
                    .user(userQuestion)
                    .system(defaultSystemPrompt)
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, resumeId))
                    .stream()
                    .content();
        } catch (MalformedURLException e) {
            log.error("请求ai失败", e);
            throw new BusinessException("请求ai失败");
        }
    }

}
