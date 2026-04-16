package example.resumeanalysishelper.mapper;

import example.resumeanalysishelper.pojo.entity.AnalysisReport;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * AI诊断分析报告结果表 Mapper 接口
 * </p>
 *
 * @author 小凳子
 * @since 2026-04-16
 */
@Mapper
public interface AnalysisReportMapper extends BaseMapper<AnalysisReport> {

}
