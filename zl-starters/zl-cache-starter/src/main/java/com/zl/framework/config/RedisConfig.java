package com.zl.framework.config;
import com.zl.common.properties.RedisProperties;
import com.zl.framework.aspect.RateLimiterAspect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis配置类
 * @Author GuihaoLv
 */
@AutoConfiguration
@Slf4j
@ConditionalOnClass(RedisConnectionFactory.class)
@AutoConfigureBefore(RedisAutoConfiguration.class)
@EnableConfigurationProperties(RedisProperties.class)
public class RedisConfig {
    @Autowired
    private RedisProperties redisProperties;


    /**
     * Redis连接工厂配置
     * @return
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(redisProperties.getHost()); // 替换为实际的 Redis 主机名
        config.setPort(redisProperties.getPort()); // 替换为实际的 Redis 端口号
        config.setPassword(redisProperties.getPassword()); // 替换为实际的 Redis 密码
        config.setDatabase(redisProperties.getDatabase()); // 替换为实际的 Redis 数据库索引
        return new LettuceConnectionFactory(config);
    }


    /**
     * RedisTemplate配置
     * @param
     * @return
     */
    @Bean
    public RedisTemplate redisTemplate(RedisConnectionFactory redisConnectionFactory){
        log.info("开始创建模板对象");
        RedisTemplate redisTemplate=new RedisTemplate();
        //设置redis的连接工厂对象
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        //设置redis key 的序列化器
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        return redisTemplate;
    }




    /**
     * 限流脚本定义
     * @return
     */
    @Bean
    public DefaultRedisScript<Long> limitScript() {
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptText(limitScriptText()); //加载Lua脚本
        redisScript.setResultType(Long.class); // 返回类型为Long
        return redisScript;
    }

    /**
     * 限流脚本
     */
    private String limitScriptText() {
        return "local key = KEYS[1]\n" +
                "local count = tonumber(ARGV[1])  -- 最大允许次数\n" +
                "local time = tonumber(ARGV[2])   -- 窗口时长(秒)\n" +
                "\n" +
                "local current = redis.call('get', key);\n" +
                "-- 情况1：计数器存在，且当前次数已经超限，直接返回当前值，拒绝访问\n" +
                "if current and tonumber(current) > count then\n" +
                "    return tonumber(current);\n" +
                "end\n" +
                "\n" +
                "-- 情况2：计数器不存在 / 未超限，次数+1\n" +
                "current = redis.call('incr', key)\n" +
                "-- 第一次自增，给key设置过期时间，开启时间窗口\n" +
                "if tonumber(current) == 1 then\n" +
                "    redis.call('expire', key, time)\n" +
                "end\n" +
                "\n" +
                "return tonumber(current);";
    }

    /**
     * 限流切面：默认启用，可通过 zl.ratelimit.enabled=false 关闭
     */
    @Bean
    @ConditionalOnProperty(prefix = "zl.ratelimit", name = "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    public RateLimiterAspect rateLimiterAspect() {
        return new RateLimiterAspect();
    }

}