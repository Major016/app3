package cn.caijiajia.themis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;

/**
 * ThemisApplication
 *
 * @author shijianpeng
 */
@SpringBootApplication
@ComponentScan({"cn.caijiajia"})
@EnableFeignClients(basePackages = {"cn.caijiajia","cn.sunline"})
@ImportResource("classpath:applicationContext.xml")
public class ThemisApplication {

    /**
     * The entry point of application.
     *
     * @param args the input arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(ThemisApplication.class, args);
    }

}
