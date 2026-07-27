package cn.caijiajia.themis.controller.asset;

import cn.caijiajia.themis.application.service.asset.AssigneeQueryService;
import cn.caijiajia.themis.dto.req.asset.AssigneeQueryReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.asset.AssigneeInfoResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 订单受让方信息查询控制器
 *
 * 供外部系统（如APP端、客服系统）调用
 * 查询订单的受让方信息和APP还款状态
 */
@Slf4j
@RestController
@RequestMapping("/api/asset/query-assignee-info")
@Api(tags = "资产包管理", description = "订单受让方信息查询")
@RequiredArgsConstructor
public class AssigneeQueryController {

    private final AssigneeQueryService assigneeQueryService;

    /**
     * 查询订单的受让方信息
     *
     * @param req 查询请求（包含订单号）
     * @return 受让方信息响应
     *
     * 请求示例：
     * POST /api/asset/query-assignee-info
     * {
     *   "orderNo": "ORD202602280001"
     * }
     *
     * 响应示例（成功，订单已关联资产包）：
     * {
     *   "code": 0,
     *   "message": "success",
     *   "data": {
     *     "orderNo": "ORD202602280001",
     *     "caseStatus": "已出让",
     *     "assetPackageBatchNo": "BATCH001",
     *     "assigneeCode": "ASSIGNEE_001",
     *     "assigneeName": "XX资产管理公司",
     *     "transferTime": "2026-02-15 10:30:00",
     *     "assigneePhone": "400-****-4567",
     *     "supportAppRepay": true
     *   }
     * }
     *
     * 响应示例（成功，订单未关联资产包）：
     * {
     *   "code": 0,
     *   "message": "success",
     *   "data": {
     *     "orderNo": "ORD202602280001",
     *     "caseStatus": "未出让",
     *     "assetPackageBatchNo": null,
     *     "assigneeCode": null,
     *     "assigneeName": null,
     *     "transferTime": null,
     *     "assigneePhone": null,
     *     "supportAppRepay": null
     *   }
     * }
     *
     * 响应示例（订单不存在）：
     * {
     *   "code": 0,
     *   "message": "success",
     *   "data": null
     * }
     *
     * 响应示例（参数错误）：
     * {
     *   "code": 10001,
     *   "message": "订单号不能为空",
     *   "data": null
     * }
     */
    @PostMapping
    @ApiOperation("查询订单受让方信息")
    public CommonResp<AssigneeInfoResp> queryAssigneeInfo(
        @RequestBody @Valid AssigneeQueryReq req) {
        return assigneeQueryService.queryAssigneeInfo(req.getOrderNo());
    }
}
