package example.resumeanalysishelper.config;

import example.resumeanalysishelper.constant.RedisConstant;
import example.resumeanalysishelper.pojo.entity.Resume;
import example.resumeanalysishelper.service.IAIService;
import example.resumeanalysishelper.service.IResumeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.data.redis.stream.Subscription;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.Executors;

/**
 * Redis Stream 配置类
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class RedisConfiguration {

    private final StringRedisTemplate redisTemplate;
    private final IAIService aiService;
    private final IResumeService resumeService;

    /**
     * 创建 StreamMessageListenerContainer
     *
     * @param connectionFactory Redis 连接工厂
     * @return StreamMessageListenerContainer
     */
    @Bean(initMethod = "start", destroyMethod = "stop")
    public StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamMessageListenerContainer(
            RedisConnectionFactory connectionFactory) {

        // 1. 构建配置选项
        StreamMessageListenerContainer.StreamMessageListenerContainerOptions<String, MapRecord<String, String, String>> options =
                StreamMessageListenerContainer.StreamMessageListenerContainerOptions.builder()
                        .pollTimeout(Duration.ofSeconds(2)) // 每次轮询的超时时间
                        //todo 优化：消息数
                        .batchSize(5)         // 每次拉取的消息数量
                        .executor(Executors.newFixedThreadPool(3))  // 自定义线程池，用于并发消费（可按 CPU 核心数调整）
                        // 消息体中的 key 和 value 使用 String 序列化（与生产者对齐）
                        .serializer(new StringRedisSerializer())
                        .build();

        // 2. 使用配置选项和连接工厂创建容器
        return StreamMessageListenerContainer.create(connectionFactory, options);
    }

    /**
     * 注册订阅，绑定消费组和监听器
     */
    @Bean
    public Subscription streamSubscription(
            StreamMessageListenerContainer<String, MapRecord<String, String, String>> container) {

        // todo 配置中创建消费者组与stream

        // 创建消费者（每个实例使用唯一消费者名，便于多实例部署）
        String consumerName = "consumer-" + UUID.randomUUID().toString().substring(0, 6);
        // GROUP_NAME是创建的消费者组名称
        Consumer consumer = Consumer.from(RedisConstant.GROUP_NAME, consumerName);

        // 指定从上次消费位置开始读取（lastConsumed）
        // STREAM_KEY是创建的队列名称
        StreamOffset<String> streamOffset = StreamOffset.create(RedisConstant.STREAM_KEY, ReadOffset.lastConsumed());

        // 定义监听器：处理拉取到的消息
        StreamListener<String, MapRecord<String, String, String>> listener =
                message -> {
                    try {
                        // 从消息体中获取 resume_id 与 resume_text
                        String resumeId = message.getValue().get("resumeId");
                        String resumeContent = message.getValue().get("resumeContent");
                        log.info("[Consumer {}] 收到任务，简历ID: {}，内容: {}", consumerName, resumeId, resumeContent);

                        // 调用Service业务逻辑处理AI调用
                        log.info("开始处理任务：{}", resumeId);
                        // 调用Service业务逻辑处理，使用resumeId为会话id
                        System.out.println(aiService.query(resumeContent, resumeId));

                        // 手动确认消息处理成功
                        // 只有确认后，Redis 才会将该消息从 Pending 列表移除
                        redisTemplate.opsForStream()
                                .acknowledge(RedisConstant.STREAM_KEY, RedisConstant.GROUP_NAME, message.getId().getValue());

                        log.info("[Consumer {}] 任务处理完成并已确认: {}", consumerName, resumeId);
                    } catch (Exception e) {
                        // 异常处理：消息不确认，Redis 会保留在 Pending 列表，后续可重试
                        // 建议在此处记录日志，并可实现重试次数判断，超过阈值则转存到死信队列
                        System.err.printf("[Consumer %s] 处理消息失败，消息将重试: %s%n", consumerName, e.getMessage());
                        log.error("处理消息失败，消息将重试: {}", e.getMessage());
                        // 注意：此处不调用 acknowledge，消息会留在 Pending 列表中
                    }
                };

        // 注册订阅，返回 Subscription 对象（Spring 管理生命周期）
        return container.receive(consumer, streamOffset, listener);
    }

}
