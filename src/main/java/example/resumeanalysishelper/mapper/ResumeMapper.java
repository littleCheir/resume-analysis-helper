package example.resumeanalysishelper.mapper;

import example.resumeanalysishelper.pojo.entity.Resume;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 简历文件元数据表 Mapper 接口
 * </p>
 *
 * @author 小凳子
 * @since 2026-04-16
 */
@Mapper
public interface ResumeMapper extends BaseMapper<Resume> {

}
