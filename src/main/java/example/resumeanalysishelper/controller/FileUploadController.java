package example.resumeanalysishelper.controller;

import example.resumeanalysishelper.constant.FileStatus;
import example.resumeanalysishelper.pojo.entity.Resume;
import example.resumeanalysishelper.result.Result;
import example.resumeanalysishelper.service.IFileService;
import example.resumeanalysishelper.service.IResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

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

}
