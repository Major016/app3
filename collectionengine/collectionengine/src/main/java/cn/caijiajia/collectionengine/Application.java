package cn.caijiajia.collectionengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan({"cn.caijiajia","cn.sunline"})
@EnableFeignClients({"cn.caijiajia","cn.sunline"})
@ImportResource("classpath:applicationContext.xml")
public class Application {

    public static void main(String[] args) {
        try{
            SpringApplication application = new SpringApplication(Application.class);
            application.run(args);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

}
