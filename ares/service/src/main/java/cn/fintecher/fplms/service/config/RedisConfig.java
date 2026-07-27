package cn.fintecher.fplms.service.config;


import cn.caijiajia.cache.core.serializers.RedisSerializersFactory;
import cn.caijiajia.cache.core.serializers.SerializerType;
import cn.caijiajia.redis.client.RedisSerializers;
import cn.fintecher.fplms.common.model.UserModel;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * @author
 * Created by ChenChang on 2017/8/3.
 */
@Configuration
public class RedisConfig {
    public void templateConfig(RedisConnectionFactory factory, RedisTemplate template) {
        template.setConnectionFactory(factory);
        Jackson2JsonRedisSerializer jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer(Object.class);
        ObjectMapper om = new ObjectMapper();
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        om.enableDefaultTyping(ObjectMapper.DefaultTyping.NON_FINAL);
        jackson2JsonRedisSerializer.setObjectMapper(om);
        om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        template.setValueSerializer(jackson2JsonRedisSerializer);
        template.setKeySerializer(new StringRedisSerializer());
        template.afterPropertiesSet();
    }


    @Bean(value ="jacksonObjectRedisTemplate")
    public RedisTemplate<String, Object> jacksonObjectRedisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        templateConfig(factory, template);
        return template;
    }

    /**
     * jacksonRedisSerializers
     *
     * @return RedisSerializers
     */
    @Bean
    public RedisSerializers jacksonRedisSerializers() {
        return RedisSerializersFactory.getSerializers(SerializerType.JACKSON);
    }
}
