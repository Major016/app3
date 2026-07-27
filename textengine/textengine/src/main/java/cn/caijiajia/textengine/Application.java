package cn.caijiajia.textengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.retry.annotation.EnableRetry;


/**
 * Application
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan("cn.caijiajia")
@ImportResource("classpath:applicationContext.xml")
@EnableRetry
public class Application {

    /**
     * args
     *
     * @param args args
     */
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(Application.class);
        application.run(args);
    }


}
