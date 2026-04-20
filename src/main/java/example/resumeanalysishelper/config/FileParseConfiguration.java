package example.resumeanalysishelper.config;

import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FileParseConfiguration {

    /**
     * 配置pdf文档解析器
     * @return
     */
    // todo 将一页pdf设为一个文档
    @Bean
    public PdfDocumentReaderConfig PdfDocumentReaderConfig() {
        return PdfDocumentReaderConfig.builder()
                .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                .withPagesPerDocument(1)
                .build();
    }

    /**
     * 配置markdown文档解析器
     * @return
     */
/*    @Bean
    public MarkdownDocumentReaderConfig MarkdownDocumentReader() {
        return MarkdownDocumentReaderConfig.builder()
                .withHorizontalRuleCreateDocument(false)
                .withIncludeCodeBlock(false)
                .withIncludeBlockquote(false)
                .build();
    }*/

}
