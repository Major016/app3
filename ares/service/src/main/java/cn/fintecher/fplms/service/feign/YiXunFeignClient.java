package cn.fintecher.fplms.service.feign;

import cn.fintecher.fplms.common.model.request.YiXunCallRecordReq;
import cn.fintecher.fplms.common.model.response.YiXunCallRecordResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "yixun", url = "${yixun.bucangurl}")
public interface YiXunFeignClient {

    @PostMapping("/api/ocs/verify")
    YiXunCallRecordResp listYiXunCallRecords(@RequestBody YiXunCallRecordReq yiXunCallRecordReq);
}
