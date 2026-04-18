package example.resumeanalysishelper.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class FileParseService {

    /**
     * 解析.md文档
     * @param file
     * @return
     */
    public String getMarkdownFileContent(MultipartFile file) {
        try {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.info("md文档解析失败");
            throw new RuntimeException(e);
        }
    }

}
