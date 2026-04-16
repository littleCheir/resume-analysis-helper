package example.resumeanalysishelper.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 简历文件元数据表
 * </p>
 *
 * @author 小凳子
 * @since 2026-04-16
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@Accessors(chain = true)
@TableName("resume")
public class Resume implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 简历唯一标识，格式 res_xxxxxxxx
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    @TableField("original_filename")
    private String originalFilename;

    /**
     * 文件在服务器上的实际存储路径
     */
    @TableField("file_path")
    private String filePath;

    /**
     * 解析后的纯文本内容，用于AI分析
     */
    @TableField("content")
    private String content;

    /**
     * 处理状态: PENDING-待处理, PROCESSING-处理中, COMPLETED-已完成, FAILED-失败
     */
    @TableField("status")
    private String status;

    @TableField("created_time")
    private LocalDateTime createdTime;

    @TableField("updated_time")
    private LocalDateTime updatedTime;


}
