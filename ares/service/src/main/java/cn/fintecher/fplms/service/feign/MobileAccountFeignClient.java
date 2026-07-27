package cn.fintecher.fplms.service.feign;


import cn.fintecher.fplms.service.model.response.QueryAllMobileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "ares", path = "/ares")
public interface MobileAccountFeignClient {

    @PostMapping("/api/workPhone/queryAllMobileDevice")
    QueryAllMobileResponse queryAllMobileDevice();
}
