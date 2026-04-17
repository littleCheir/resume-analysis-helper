package example.resumeanalysishelper.service.impl;

import example.resumeanalysishelper.constant.FileStatus;
import example.resumeanalysishelper.pojo.entity.Resume;
import example.resumeanalysishelper.result.Result;
import example.resumeanalysishelper.service.IFileService;
import example.resumeanalysishelper.service.IResumeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements IFileService {

    // 允许的文件类型
    private final String ALLOW_FILE_FORMAT = ".pdf";
    // 时间格式
    private final SimpleDateFormat DATA_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    private final IResumeService resumeService;

    @Override
    public Result<String> upload(MultipartFile file) {
        // 判断文件是否为空
        if (file == null) {
            return Result.error("文件不能为空");
        }
        // 限定文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(ALLOW_FILE_FORMAT)) {
            return Result.error("请上传pdf文件");
        }
        // 构建文件
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String fileName = DATA_FORMAT.format(new Date()) + "_" + uuid + "_" + originalFilename;
        File newFile = new File("D:\\program\\idea\\resume-analysis-helper\\src\\main\\resources\\resume\\" + fileName);
        // 构建resume对象
        Resume resume = Resume.builder()
                .id("res_" + uuid)
                .originalFilename(originalFilename)
                .filePath(newFile.getAbsolutePath())
                .createdTime(LocalDateTime.now())
                .updatedTime(LocalDateTime.now())
                .status(FileStatus.PENDING)
                .build();// 待处理
        try {
            // 将文件保存在本地
            file.transferTo(newFile);
            // 数据库中插入resume
            resumeService.save(resume);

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
            return Result.error("文件保存失败");
        }
    }

}
