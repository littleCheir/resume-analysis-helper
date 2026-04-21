package example.resumeanalysishelper.component;

import example.resumeanalysishelper.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileParseService {

    private final PdfDocumentReaderConfig pdfDocumentReaderConfig;
    private final PgVectorStore pgVectorStore;

    /**
     * 解析.md文档
     * @param file
     * @return
     */
    public Document getDocsFromMD(MultipartFile file, String resumeName) {
        String fileName = file.getName();
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            // 整份简历作为 content，不做任何切分
            Document document = new Document(
                    content,
                    Map.of(
                            "resume_id", resumeName,          // 关联原始在数据库中的ID
                            "file_name", fileName,
                            "type", "resume_case"            // 标记类型
                    )
            );
            log.info("文档：{}", document);
            return document;
        } catch (Exception e) {
            log.info("md文档解析失败");
            throw new BusinessException("文件解析失败");
        }
    }

    /**
     * 解析.pdf文档
     * @return
     */
    // todo 未优化
    public List<Document> getDocsFromPdf(MultipartFile file) {
        String fileName = file.getName();
        try {
            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(
                    "classpath:resume/" + fileName,
                    pdfDocumentReaderConfig
            );
            return pdfReader.read();
        } catch (Exception e) {
            log.info("pdf文档解析失败: {}", e.getMessage());
        }
        return null;
    }

}
