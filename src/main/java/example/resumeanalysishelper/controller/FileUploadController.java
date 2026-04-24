package example.resumeanalysishelper.controller;

import example.resumeanalysishelper.pojo.result.Result;
import example.resumeanalysishelper.service.IFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/file")
@Tag(name = "文件相关接口")
public class FileUploadController {

    private final IFileService fileService;

    @PostMapping("/upload")
    @Operation(summary = "文件上传接口", description = "目前支持md文件")
    public Result<String> upload(MultipartFile file) {
        log.info("文件上传");
        return fileService.upload(file);
    }

    @GetMapping("/chat")
    @Operation(summary = "用户简历对话接口")
    public Flux<String> chat(String resumeId, String userQuestion) {
        log.info("用户简历对话");
        return fileService.chatWithResume(resumeId, userQuestion);
    }

}
