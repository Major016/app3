package cn.caijiajia.aresplus.controller.workbench;

import cn.caijiajia.aresplus.application.service.workbench.WorkbenchService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.workbech.RiskAdjustAmountRequest;
import cn.caijiajia.aresplus.dto.resp.workbech.RiskAdjustAmountFieldConfigResponse;
import cn.caijiajia.aresplus.dto.resp.workbech.RiskAdjustAmountListResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 工作台
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping("/api/workbench")
public class WorkbenchController {
    @Resource
    private WorkbenchService workbenchService;

    @ApiOperation(value = "风险调额信息搜索项数据获取", notes = "风险调额信息搜索项数据获取")
    @GetMapping("/risk/adjustment/field/config")
    public RiskAdjustAmountFieldConfigResponse getRiskAdjustmentFieldConfig() {
        return workbenchService.getRiskAdjustmentFieldConfig();
    }

    @ApiOperation(value = "风险调额信息数据获取", notes = "风险调额信息数据获取")
    @PostMapping("/risk/adjustment/list")
    public PageResponse<RiskAdjustAmountListResponse> getRiskAdjustmentList(@Valid @RequestBody RiskAdjustAmountRequest request) {
        return workbenchService.getRiskAdjustmentList(request);
    }

}
