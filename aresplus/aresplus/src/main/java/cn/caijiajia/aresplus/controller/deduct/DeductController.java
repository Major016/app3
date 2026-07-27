package cn.caijiajia.aresplus.controller.deduct;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.deduct.DeductService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.deduct.DeductBatchManualFrontDataReq;
import cn.caijiajia.aresplus.dto.req.deduct.DeductBatchManualReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.deduct.DeductBatchManualFrontDataResp;
import cn.caijiajia.aresplus.dto.resp.deduct.DeductBatchManualResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 案件扣款
 *
 * @author shijianpeng
 */
@Api(value = "案件扣款")
@Slf4j
@RestController
@RequestMapping("/case/deduct")
public class DeductController {
    @Resource
    private DeductService deductService;

    @ApiOperation(value = "全量扣款-前置数据查询", notes = "全量扣款-前置数据查询")
    @PostMapping(value = "/manual/batch/front/data")
    public CommonResult<DeductBatchManualFrontDataResp> getDeductManualBatchFrontData(@Valid @RequestBody DeductBatchManualFrontDataReq req,
                                                                                      @ApiIgnore @CurrentOperator UserModel userModel) {
        return CommonResultUtil.success(deductService.getDeductManualBatchFrontData(req, userModel));
    }

    @ApiOperation(value = "全量扣款-全量扣款提交", notes = "全量扣款-全量扣款提交")
    @PostMapping(value = "/manual/batch")
    public CommonResult<DeductBatchManualResp> deductByBatchManual(@Valid @RequestBody DeductBatchManualReq req,
                                                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        deductService.deductBatchManualCheckAndSubmit(req, userModel);
        return CommonResultUtil.success();
    }

}
