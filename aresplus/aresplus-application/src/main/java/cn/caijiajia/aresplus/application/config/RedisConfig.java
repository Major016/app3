package cn.caijiajia.aresplus.application.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * redis缓存配置
 */
@Configuration
public class RedisConfig {

    /**
     * 配置Redis模板的函数。
     * 该方法通过接收Redis连接工厂和Redis模板对象，对Redis模板进行配置，以便在后续的Redis操作中使用。
     *
     * @param factory Redis连接工厂，用于创建Redis连接。
     * @param template Redis模板，提供了一种操作Redis数据的高级抽象，通过配置可以适应不同的需求。
     */
    public void templateConfig(RedisConnectionFactory factory, RedisTemplate template) {
        template.setConnectionFactory(factory);
        template.setValueSerializer(new StringRedisSerializer());
        template.setKeySerializer(new StringRedisSerializer());
        template.afterPropertiesSet();
    }

    /**
     * 创建并配置一个适用于存储Java对象的RedisTemplate。
     * 这个模板使用Jackson序列化和反序列化Java对象，使得可以方便地将Java对象存储到Redis中，并且可以反向操作。
     *
     * @param factory Redis连接工厂，用于创建Redis连接。
     * @return 配置好的RedisTemplate实例，可以用于操作Redis中的键值对，其中值可以是任意Java对象。
     */
    @Bean(value ="jacksonObjectRedisTemplate")
    public RedisTemplate<String, Object> jacksonObjectRedisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        templateConfig(factory, template);
        return template;
    }
}
