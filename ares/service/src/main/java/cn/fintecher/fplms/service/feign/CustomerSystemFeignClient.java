package cn.fintecher.fplms.service.feign;


import cn.fintecher.fplms.common.model.response.CustomerAttachmentResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "customersystem", path = "/customersystem")
public interface CustomerSystemFeignClient {

    /**
     * 获取客服小结
     */
    @PostMapping("/crm/csr/users/{uid}/inbound/{connectionId}/service_records")
    String getCustomerServiceSummary(@PathVariable("uid") String uid, @PathVariable("connectionId") String connectionId);

    /**
     * 获取客服小结V2
     */
    @PostMapping("/crm/csr/users/{uid}/service_records")
    String getCustomerServiceSummaryV2(@PathVariable("uid") String uid);
    /**
     * 获取客服小结V2
     */
    @GetMapping("/workOrders/attachments")
    List<CustomerAttachmentResp> getAttachments(@RequestParam("privateOrderNo") String privateOrderNo);
    /**
     * 获取客服进线记录
     */
    @GetMapping("sessions/{uid}/inline/records")
    String getInboundRecords(@PathVariable("uid") String uid,@RequestParam(name ="startTime",required = false) Long startTime,
                             @RequestParam(name ="endTime",required = false) Long endTime);
}
