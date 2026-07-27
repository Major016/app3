package cn.caijiajia.aresplus.application.service.workbench;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.workbech.RiskAdjustAmountRequest;
import cn.caijiajia.aresplus.dto.resp.workbech.RiskAdjustAmountFieldConfigResponse;
import cn.caijiajia.aresplus.dto.resp.workbech.RiskAdjustAmountListResponse;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 工作台
 *
 * @author shijianpeng
 */
@Service
public class WorkbenchService {
    @Resource
    private RiskAdjustAmountService riskAdjustAmountService;

    /**
     * 获取风险调额信息搜索项数据
     *
     * @return RiskAdjustAmountFieldConfigResponse
     */
    public RiskAdjustAmountFieldConfigResponse getRiskAdjustmentFieldConfig() {
        return riskAdjustAmountService.getRiskAdjustmentFieldConfig();
    }

    /**
     * 风险调额信息数据获取
     *
     * @param request request
     * @return PageDataResponse<RiskAdjustAmountListResponse>
     */
    public PageResponse<RiskAdjustAmountListResponse> getRiskAdjustmentList(RiskAdjustAmountRequest request) {
        return riskAdjustAmountService.getRiskAdjustmentList(request);
    }

}
