package cn.caijiajia.collectionmeasure.controller.measure;

import cn.caijiajia.collectionmeasure.application.service.measure.MeasurePlanService;
import cn.caijiajia.collectionmeasure.domain.enums.RecordStatusEnum;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/24 13:51
 */
@RestController
@Api(value = "测算方案管理")
@RequestMapping("/plan")
public class MeasurePlanController {

    @Resource
    private MeasurePlanService planService;


    @ApiOperation("方案添加")
    @PostMapping("/add")
    public CommonResult add(@Valid @RequestBody MeasurePlanAddReq req){
        planService.addPlan(req);
        return CommonResult.ok();
    }

    @ApiOperation("查看方案明细、复制")
    @GetMapping("/detail")
    public CommonResult<MeasurePlanResp> detail(@RequestParam("planCode") @NotNull String planCode){
        return CommonResult.ok(planService.getPlanDetail(planCode));
    }

    @ApiOperation("方案编辑")
    @PostMapping("/update")
    public CommonResult update(@Valid @RequestBody MeasurePlanUpdateReq req){
        planService.updatePlan(req);
        return CommonResult.ok();
    }

    @ApiOperation("方案删除")
    @PostMapping("/delete")
    public CommonResult<?> delete(@Valid @RequestBody MeasurePlanReq req) {
        planService.deletePlan(req.getPlanCode());
        return CommonResult.ok();
    }

    @PostMapping("/list")
    @ApiOperation("测算方案列表查询")
    public CommonResult<PageResponse<MeasurePlanResp>> list(@Valid @RequestBody MeasurePlanQueryReq req) {
        return CommonResult.ok(planService.listPlan(req));
    }

    @PostMapping("/index/list")
    @ApiOperation("获取方案的指标信息")
    public CommonResult<PageResponse<MeasureIndexInfoResp>> getPlanIndexDetail(@Valid @RequestBody MeasurePlanIndexReq req) {
        return CommonResult.ok(planService.getPlanIndexDetail(req));
    }

    @PostMapping("/user/list")
    @ApiOperation("获取方案的用户基本信息")
    public CommonResult<PageResponse<QueryUserInfoResp>> userInfoList(@Valid @RequestBody MeasureSelectUserReq req) {
        return CommonResult.ok(planService.getSelectEmployInfo(req));
    }

    @PostMapping("/trial")
    @ApiOperation("绩效方案试跑")
    public CommonResult<?> trial(@Valid @RequestBody MeasurePlanTrialReq measureAreaReq) {
        planService.trail(measureAreaReq);
        return CommonResult.ok();
    }

    @ApiOperation("下拉框回显可用方案")
    @GetMapping("/enable/list")
    public CommonResult<List<SelectMeasurePlanResp>> enablePlanList( @RequestParam(value = "scene", required = false) String scene, @RequestParam("tenantCode") String tenantCode){
        return CommonResult.ok(planService.enablePlanList(scene, tenantCode));
    }

    @ApiOperation("方案计算详情")
    @GetMapping("/calculate/detail")
    public CommonResult<PlanCalculateDetailResp> planCalculateDetail(@RequestParam("planCode") String planCode,
                                                                     @RequestParam(name = "limitYearMonth", required = false)
                                                                     @DateTimeFormat(pattern = "yyyy年M月") Date limitYearMonth){
        return CommonResult.ok(planService.planCalculateDetail(planCode, limitYearMonth, null));
    }

    @GetMapping("/get/user/planScene")
    @ApiOperation(value = "获取方案场景")
    public CommonResult<List<SelectElementResp>> getMeasurePlanScene() {
        return CommonResult.ok(planService.getMeasurePlanScene());
    }

}
