package cn.caijiajia.aresplus.application.service.workOrder;


import cn.caijiajia.aresplus.application.service.workOrder.resp.CustomerAttachmentResp;
import cn.caijiajia.aresplus.application.service.workOrder.resp.QuerySelectConfResp;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * The interface Customer system feign client.
 *
 * @author shijianpeng
 */
@FeignClient(name = "customersystem", path = "/customersystem")
public interface CustomerSystemFeignClient {
    /**
     * 获取客服小结V2
     *
     * @param privateOrderNo the private order no
     * @return the attachments
     */
    @GetMapping("/workOrders/attachments")
    List<CustomerAttachmentResp> getAttachments(@RequestParam("privateOrderNo") String privateOrderNo);

    /**
     * 查询下拉框配置
     * @return CommonResult<QuerySelectConfResp>
     */
    @GetMapping("/crm/workOrder/querySelectConf")
    CommonResult<QuerySelectConfResp> querySelectConf();
}
