package example.resumeanalysishelper.service;

import example.resumeanalysishelper.pojo.result.Result;
import org.springframework.web.multipart.MultipartFile;

public interface IFileService {
    /**
     * 文件上传
     *
     * @param file
     * @return
     */
    public Result<String> upload(MultipartFile file);

}
