package cn.caijiajia.aresplus.application.service.workOrder;

import cn.caijiajia.aresplus.application.service.workOrder.resp.QuerySelectConfResp;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
/**
 * 新客服平台服务
 * @author caijiajia
 * @description
 * @date 2025/11/03
 */
@FeignClient(name = "customerportal", path = "/customerportal")
public interface CustomerportalFeignClient {
    /**
     * 查询下拉框配置
     * @return CommonResult<QuerySelectConfResp>
     */
    @GetMapping("/workOrder/template/querySelectConf")
    CommonResult<QuerySelectConfResp> querySelectConf();
}
