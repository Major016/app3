package cn.caijiajia.collectionchannel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;

/**
 * The type Application.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients({"cn.sunline", "cn.caijiajia"})
@ComponentScan({"cn.caijiajia"})
@ImportResource("classpath:applicationContext.xml")
public class Application {

    /**
     * The entry point of application.
     *
     * @param args the input arguments
     */
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(Application.class);
        application.run(args);
    }

}
