package cn.caijiajia.collectionmeasure.controller.badge;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.service.badge.BadgeConfigureService;
import cn.caijiajia.collectionmeasure.application.service.measure.MeasurePlanService;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import cn.caijiajia.collectionmeasure.dto.vo.TrialResultDownloadVo;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 勋章管理
 */
@RestController
@Api(value = "徽章管理")
@RequestMapping("/badge/configure")
@Slf4j
public class BadgeConfigureController {

    @Resource
    private BadgeConfigureService badgeConfigureService;

    @Resource
    private MeasurePlanService measurePlanService;

    @Resource
    private Configs configs;

    /**
     * 新增勋章
     *
     * @param req BadgeConfigAddOrUpdateReq
     * @return CommonResult
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增勋章配置")
    public CommonResult addBadge(@Validated @RequestBody BadgeConfigAddOrUpdateReq req) {
        badgeConfigureService.add(req);
        return CommonResult.ok();
    }

    /**
     * 修改勋章
     *
     * @param req BadgeConfigAddOrUpdateReq
     * @return CommonResult
     */
    @PostMapping("/update")
    @ApiOperation(value = "修改勋章配置")
    public CommonResult updateBadge(@Validated @RequestBody BadgeConfigAddOrUpdateReq req) {
        badgeConfigureService.update(req);
        return CommonResult.ok();
    }

    /**
     * 查询勋章列表
     *
     * @param req BadgeListConfigQueryReq
     * @return CommonResult<List < badgeConfigListShowResp>>
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询勋章配置列表")
    public CommonResult<PageResponse<BadgeConfigListShowResp>> list(@Validated @RequestBody BadgeListConfigQueryReq req) {
        return CommonResult.ok(badgeConfigureService.list(req));
    }

    /**
     * 查询勋章详情，复制接口
     *
     * @param badgeKey   badgeKey
     * @param tenantCode 业务线(租户)代码
     * @return CommonResult<BadgeConfigDetailResp>
     */
    @GetMapping("/detail")
    @ApiOperation(value = "查询勋章配置详情，复制接口")
    public CommonResult<BadgeConfigDetailResp> detail(@RequestParam String badgeKey, @RequestParam String tenantCode) {
        return CommonResult.ok(badgeConfigureService.detail(badgeKey, tenantCode));
    }

    /**
     * 勋章复制接口
     *
     * @param badgeKey   badgeKey
     * @param tenantCode 业务线(租户)代码
     * @return CommonResult<BadgeConfigDetailResp>
     */
    @GetMapping("/copy")
    @ApiOperation(value = "勋章复制接口")
    public CommonResult<BadgeConfigDetailResp> copy(@RequestParam String badgeKey, @RequestParam String tenantCode) {
        return CommonResult.ok(badgeConfigureService.copy(badgeKey, tenantCode));
    }

    /**
     * 获取勋章相关的方案
     *
     * @param tenantCode tenantCode
     * @return CommonResult<List < SelectElementResp>>
     */
    @GetMapping("/get/plan")
    @ApiOperation(value = "获取勋章相关的方案")
    public CommonResult<List<SelectElementResp>> getBadgePlan(@RequestParam String tenantCode) {
        //先判断是否有值
        if (StringUtils.isEmpty(tenantCode)) {
            return CommonResult.ok(Lists.newArrayList());
        }
        List<SelectElementResp> planSelectData = measurePlanService.getPlanSelectData(tenantCode);
        return CommonResult.ok(planSelectData);
    }

    /**
     * 勋章运行或者结束运行
     *
     * @param badgeKey       badgeKey
     * @param tenantCode     业务线(租户)代码
     * @param whetherWorking 0为结束运行，1为运行
     * @return CommonResult
     */
    @GetMapping("/whetherWorking")
    @ApiOperation(value = "勋章配置运行或者结束运行，whetherWorking为0为结束运行，1为运行")
    public CommonResult working(@RequestParam String badgeKey, @RequestParam String tenantCode, @RequestParam Integer whetherWorking) {
        badgeConfigureService.working(badgeKey, tenantCode, whetherWorking);
        return CommonResult.ok();
    }

    /**
     * 勋章试跑
     *
     * @param req badgeConfigTrialReq
     * @return CommonResult<?>
     */
    @PostMapping("/trial")
    @ApiOperation("试跑")
    public CommonResult<?> trial(@Valid @RequestBody BadgeConfigTrialReq req) {
        String taskId = badgeConfigureService.trial(req);
        Map<String, Object> payload = new HashMap<>();
        payload.put("taskId", taskId);
        return CommonResult.ok(payload);
    }

    /**
     * 勋章试跑任务列表
     *
     * @param req req
     * @return CommonResult<List < BadgeTrialTaskShowResp>>
     */
    @PostMapping("/trial/list")
    @ApiOperation("试跑任务列表")
    public CommonResult<PageResponse<BadgeTrialTaskShowResp>> trial(@Valid @RequestBody BadgeTrialQueryReq req) {
        return CommonResult.ok(badgeConfigureService.trialList(req));
    }

    /**
     * 勋章试跑结果查询
     *
     * @param req badgeTrialQueryReq
     * @return CommonResult<PageResponse < BadgeTrialTaskResultShowResp>>
     */
    @PostMapping("/trial/detail/result")
    @ApiOperation("试跑任务结果查看")
    public CommonResult<PageResponse<BadgeTrialTaskResultShowResp>> trialList(@Valid @RequestBody BadgeTrialResultQueryReq req) {
        return CommonResult.ok(badgeConfigureService.trialDetailResult(req));
    }

    /**
     * 勋章试跑结果明细下载
     *
     * @param req      badgeTrialQueryReq
     * @param response HttpServletResponse
     */
    @ApiOperation("试跑结果明细下载")
    @PostMapping("/trial/detail/result/download")
    public void download(@Valid @RequestBody BadgeTrialResultQueryReq req, HttpServletResponse response) {
        try {
            // 拉数
            List<TrialResultDownloadVo> list = badgeConfigureService.buildTrialDetailData(req);

            // 文件名
            String base = "徽章" + req.getBadgeKey() + "的试跑结果_" + req.getTaskId();
            String encoded = URLEncoder.encode(base, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");

            // 响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename*=utf-8''" + encoded + ".xlsx");

            // 写 Excel
            try (ExcelWriter writer = EasyExcel.write(response.getOutputStream(), TrialResultDownloadVo.class).build()) {
                WriteSheet sheet = EasyExcel.writerSheet(0, "Data").build();
                writer.write(list, sheet);
            }
        } catch (Exception e) {
            log.error("试跑结果明细下载失败", e);
            // 失败时返回 JSON 错误（与参考实现一致的用户体验）
            try {
                response.reset();
                response.setContentType("application/json");
                response.setCharacterEncoding("utf-8");
                Map<String, Object> map = new HashMap<>();
                map.put("status", "failure");
                map.put("message", "下载文件失败，原因：" + e.getMessage());
                response.getWriter().println(com.alibaba.fastjson.JSON.toJSONString(map));
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * 获取勋章下拉框数据
     *
     * @param tenantCode 租户代码，可选
     * @return CommonResult<List < SelectElementResp>> SelectElementResp中value为勋章code，name为勋章名称
     */
    @GetMapping("/get/badge")
    @ApiOperation(value = "获取勋章下拉框数据")
    public CommonResult<List<SelectElementResp>> getBadgeNames(@RequestParam(value = "tenantCode", required = false) String tenantCode) {
        return CommonResult.ok(badgeConfigureService.getBadgeOptions(tenantCode));
    }

    /**
     * 获取用户业务线
     *
     * @return CommonResult<List < SelectElementResp>>
     */
    @GetMapping("/get/user/tenantCode")
    @ApiOperation(value = "获取用户的业务线")
    public CommonResult<List<SelectElementResp>> getUserTenantCode() {
        return CommonResult.ok(badgeConfigureService.getUserTenantCode());
    }
}
