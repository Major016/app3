package cn.caijiajia.collectioncore.config.configuration;

import feign.codec.Encoder;
import feign.form.spring.SpringFormEncoder;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Feign解决文件上传编码问题
 *
 * @author xiongzixuan
 * @date 2022/3/7 2:52 下午
 */
@Configuration
public class FeignUploadFileEncoderConfig {

    @Autowired
    private ObjectFactory<HttpMessageConverters> messageConverters;

    /**
     * 配置Feign的表单编码器。
     * <p>
     * 该方法创建并返回一个SpringFormEncoder实例，它使用SpringEncoder来处理HTTP请求的表单数据编码。SpringFormEncoder是Feign的一个自定义编码器，
     * 它利用Spring的HttpMessageConverters来序列化请求参数。这种配置使得Feign能够支持更丰富的数据类型，而不仅仅是简单的字符串或数值参数。
     * </p>
     * <p>
     * 使用@Bean注解表明该方法将返回一个被Spring容器管理的bean实例。这个bean将被用于Feign客户端，以支持表单数据的提交。
     * </p>
     *
     * @return SpringFormEncoder实例，用于Feign客户端的表单数据编码。
     */
    @Bean
    public Encoder feignFormEncoder() {
        return new SpringFormEncoder(new SpringEncoder(messageConverters));
    }
}
