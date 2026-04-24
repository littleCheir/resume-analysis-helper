package example.resumeanalysishelper.service;

import example.resumeanalysishelper.pojo.result.Result;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

public interface IFileService {
    /**
     * 文件上传
     *
     * @param file
     * @return
     */
    public Result<String> upload(MultipartFile file);

    /**
     * 与简历进行对话
     *
     * @param resumeId
     * @param userQuestion
     * @return
     */
    Flux<String> chatWithResume(String resumeId, String userQuestion);
}
