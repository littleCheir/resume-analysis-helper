package example.resumeanalysishelper.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * AI诊断分析报告结果表
 * </p>
 *
 * @author 小凳子
 * @since 2026-04-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("analysis_report")
public class AnalysisReport implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 关联resume表的外键
     */
    @TableField("resume_id")
    private String resumeId;

    @TableField("overall_score")
    private Integer overallScore;

    /**
     * 项目深度
     */
    @TableField("project_depth")
    private Integer projectDepth;

    /**
     * 技术深度
     */
    @TableField("skill_match")
    private Integer skillMatch;

    /**
     * 内容顺序合理性
     */
    @TableField("content")
    private Integer content;

    /**
     * 技术名词大小写规范性
     */
    @TableField("name_score")
    private Integer nameScore;

    /**
     * 结构化的问题列表，格式: [{"type":"...", "location":"..."}]
     */
    @TableField("issues_json")
    private String issuesJson;

    /**
     * 结构化的改进建议列表
     */
    @TableField("suggestions_json")
    private String suggestionsJson;

    @TableField("full_report_text")
    private String fullReportText;

    @TableField("created_time")
    private LocalDateTime createdTime;


}
