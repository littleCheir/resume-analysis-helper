package example.resumeanalysishelper.redis;

import example.resumeanalysishelper.common.exception.BusinessException;
import example.resumeanalysishelper.constant.RedisConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Redis Stream 生产者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisStreamProducer {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 生产者将任务添加到队列中
     */
    public void addTaskToQueue(Map<String, String> task) {
        // 添加任务到队列中
        // todo 设置队列最大长度
        try {
            stringRedisTemplate.opsForStream().add(
                    RedisConstant.STREAM_KEY,
                    task
            );
        } catch (Exception e) {
            log.error("添加任务到队列失败", e);
            throw new BusinessException("添加任务到队列失败");
        }
    }

}
