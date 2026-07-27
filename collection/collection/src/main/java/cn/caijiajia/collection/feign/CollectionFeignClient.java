package cn.caijiajia.collection.feign;

import cn.caijiajia.collection.bo.PageBean;
import cn.caijiajia.collection.dto.UserMonitorRequest;
import cn.caijiajia.collection.dto.UserMonitorResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/6/21 14:31
 */
@FeignClient(name = "collection" , path = "/collection")
public interface CollectionFeignClient {

    /**
     * 用户监控
     * @param userMonitorRequest
     */
    @PostMapping("userMonitoring/query")
    PageBean<UserMonitorResponse> userMonitor(@RequestBody UserMonitorRequest userMonitorRequest);
}
