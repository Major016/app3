package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.form.Record;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * @Auther: roman.xu
 * @Date: 2019-06-20 20:03
 * @Description:
 */
@FeignClient(value = "echo",path ="/echo")
public interface EchoFeignDelegator {

    @PutMapping(value = "/records/durations")
    int updateDurations(@RequestBody List<Record> records);

}
