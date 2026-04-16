package example.resumeanalysishelper.controller;

import example.resumeanalysishelper.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("/file")
@Tag(name = "文件相关接口")
public class FileUploadController {

    // 允许的文件类型
    private final String ALLOW_FILE_FORMAT = ".md";
    // 时间格式
    private final SimpleDateFormat DATA_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    @PostMapping("/upload")
    @Operation(summary = "文件上传接口", description = "目前支持md文件")
    public Result<String> upload(MultipartFile file) {
        // 判断文件是否为空
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        // 限定文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(ALLOW_FILE_FORMAT)) {
            return Result.error("请上传md文件");
        }
        try {
            // 将文件保存在本地
            String uuid = UUID.randomUUID().toString().replace("-", "");
            String fileName = DATA_FORMAT.format(new Date()) + "_" + uuid + "_" + originalFilename;
            File newFile = new File("D:\\program\\idea\\resume-analysis-helper\\src\\main\\resources\\resume\\" + fileName);
            file.transferTo(newFile);
            return Result.success("文件保存成功" + newFile.getAbsoluteFile());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("文件保存失败");
        }
    }

}
