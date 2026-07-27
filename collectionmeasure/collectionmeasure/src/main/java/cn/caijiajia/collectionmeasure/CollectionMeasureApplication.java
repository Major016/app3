package cn.caijiajia.collectionmeasure;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;

/**
 * CollectionMeasure application main
 *
 * @author shijianpeng
 */
@SpringBootApplication
@ComponentScan({"cn.caijiajia"})
@ImportResource("classpath:applicationContext.xml")
public class CollectionMeasureApplication {

    public static void main(String[] args) {
        SpringApplication.run(CollectionMeasureApplication.class, args);
    }

}
