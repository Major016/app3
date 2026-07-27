package cn.caijiajia.collection;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients({"cn.sunline", "cn.caijiajia"})
@ComponentScan({"cn.caijiajia","cn.sunline"})
@EnableAutoConfiguration(exclude = {org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration.class, cn.caijiajia.aws.service.sthree.starter.S3StoreMapperAutoConfiguration.class})
@ImportResource({"classpath:applicationContext.xml", "classpath:applicationContext-loan-proxy.xml"})
public class Application {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(Application.class);
        application.run(args);
    }

}