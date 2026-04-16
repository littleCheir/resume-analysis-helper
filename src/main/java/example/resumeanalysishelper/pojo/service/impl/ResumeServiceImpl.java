package example.resumeanalysishelper.pojo.service.impl;

import example.resumeanalysishelper.pojo.entity.Resume;
import example.resumeanalysishelper.pojo.mapper.ResumeMapper;
import example.resumeanalysishelper.pojo.service.IResumeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 简历文件元数据表 服务实现类
 * </p>
 *
 * @author 小凳子
 * @since 2026-04-16
 */
@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements IResumeService {

}
