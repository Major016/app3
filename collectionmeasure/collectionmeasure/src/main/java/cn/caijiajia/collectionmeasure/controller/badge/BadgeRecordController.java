package cn.caijiajia.collectionmeasure.controller.badge;

import cn.caijiajia.collectionmeasure.application.service.badge.BadgeRecordService;
import cn.caijiajia.collectionmeasure.dto.req.BadgeListQueryReq;
import cn.caijiajia.collectionmeasure.dto.req.ManualGrantReq;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * BadgeRecordController
 * @author sukailiang
 * @version 1.0
 * @date 2023/09/08
 */
@RestController
@Api(value = "勋章记录")
@RequestMapping("/badge")
@Slf4j
public class BadgeRecordController {

    @Resource
    private BadgeRecordService badgeRecordService;

    /**
     * 查询徽章记录列表
      * @param req badgeListQueryReq
     * @return CommonResult<List<badgeListShowResp>>
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询勋章记录列表")
    public CommonResult<PageResponse<BadgeListShowResp>> list(@Validated @RequestBody BadgeListQueryReq req) {
        return CommonResult.ok(badgeRecordService.list(req));
    }

    /**
     * 勋章运行或者结束运行
     * @param achieveNo achieveNo
     * @return CommonResult
     */
    @GetMapping("/recycle")
    @ApiOperation(value = "徽章回收")
    public CommonResult recycle(@RequestParam String achieveNo) {
        badgeRecordService.recycle(achieveNo);
        return CommonResult.ok();
    }

    /**
     * 人工发放徽章
     * @param req ManualGrantReq
     * @return CommonResult<List<badgeListShowResp>>
     */
    @PostMapping("/manual/grant")
    @ApiOperation(value = "人工发放徽章")
    public CommonResult manualGrant(@Validated @RequestBody ManualGrantReq req) {
        badgeRecordService.manualGrant(req);
        return CommonResult.ok();
    }

    /**
     * 人工发放徽章审批
     * @param achieveNo achieveNo
     * @param approveStatus approveStatus
     * @return CommonResult
     */
    @PostMapping("/manual/grant/approve")
    @ApiOperation(value = "人工发放徽章审批")
    public CommonResult manualGrantApprove(@RequestParam String achieveNo, @RequestParam Integer approveStatus) {
        badgeRecordService.manualGrantApprove(achieveNo, approveStatus);
        return CommonResult.ok();
    }
}
