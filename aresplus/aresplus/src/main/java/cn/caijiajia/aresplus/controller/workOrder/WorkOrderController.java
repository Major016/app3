package cn.caijiajia.aresplus.controller.workOrder;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.workOrder.WorkOrderService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.workOrder.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.workOrder.TransferUserQueryResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderCreateResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderEnumResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderQueryWorkOrderResp;
import cn.caijiajia.aresplus.dto.vo.workOrder.*;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 工单
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping("/work/order")
public class WorkOrderController {
    @Resource
    private WorkOrderService workOrderService;

    /**
     * 工单列表
     *
     * @param req req
     * @return PageResponse < WorkOrderListVO>
     */
    @ApiOperation(value = "工单列表", notes = "工单列表")
    @PostMapping("/list")
    public PageResponse<WorkOrderListVO> queryWorkOrderList(@RequestBody @Valid WorkOrderListReq req) {
        // 查询工单列表
        return workOrderService.queryWorkOrderList(req);
    }

    /**
     * 工单详情
     * @param req req
     * @return WorkOrderDetailVO
     */
    @ApiOperation(value = "工单详情", notes = "工单详情")
    @PostMapping("/get")
    public WorkOrderDetailVO queryWorkOrderDetail(@RequestBody @Valid WorkOrderDetailReq req) {
        // 查询工单详情
        return workOrderService.queryWorkOrderDetail(req);
    }

    /**
     * 工单处理历史列表
     *
     * @param req req
     * @return PageResponse<WorkOrderHandleRecordVO>
     */
    @ApiOperation(value = "工单处理历史列表", notes = "工单处理历史列表")
    @PostMapping("/handle/record/list")
    public PageResponse<WorkOrderHandleRecordVO> queryWorkOrderHandleRecord(@RequestBody @Valid WorkOrderHandleListReq req) {
        // 查询工单处理历史列表
        return workOrderService.queryWorkOrderHandleRecord(req);
    }

    /**
     * 查询号码明文
     *
     * @param req req
     * @return WorkOrderSensitiveDetailVO
     */
    @ApiOperation(value = "查询号码明文", notes = "查询号码明文")
    @PostMapping(value = "/mobile/decode")
    public WorkOrderSensitiveDetailVO decodeContactMobile(@RequestBody @Valid WorkOrderSensitiveDetailReq req) {
        // 查询号码明文
        return workOrderService.decodeContactMobile(req);
    }

    /**
     * 发起工单[服务间使用]
     *
     * @param req req
     * @return CommonResult<WorkOrderCreateResp>
     */
    @ApiOperation(value = "发起工单", notes = "发起工单")
    @PostMapping("/create")
    public CommonResult<WorkOrderCreateResp> createWorkOrder(@RequestBody WorkOrderCreateReq req) {
        return workOrderService.tryCreateWorkOrder(req);
    }

    /**
     * 工单Uid编辑
     *
     * @param req req
     * @return CommonResp<?>
     */
    @ApiOperation(value = "工单Uid编辑", notes = "工单Uid编辑")
    @PostMapping("/uid/update")
    public CommonResult<?> updateOrderUid(@RequestBody @Valid WorkOrderUpdaterUidReq req) {
        workOrderService.updateOrderUid(req);
        return CommonResultUtil.success();
    }

    /**
     * 工单处理
     *
     * @param req req
     * @return CommonResp<?>
     */
    @ApiOperation(value = "工单处理", notes = "工单处理")
    @PostMapping("/handle")
    public CommonResult<?> handleOrder(@RequestBody @Valid WorkOrderHandleReq req) {
        // 工单处理
        return workOrderService.handleOrder(req);
    }

    /**
     * 工单作废
     * @param req req
     * @param userModel userModel
     * @return CommonResult<?>
     */
    @ApiOperation(value = "工单作废", notes = "工单作废")
    @PostMapping("/cancel")
    public CommonResult<?> orderCancel(@RequestBody @Valid WorkOrderCancelReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        // 工单处理
        return workOrderService.orderCancel(req, userModel);
    }

    /**
     * 工单转派用户名单
     *
     * @param req req
     * @return CommonResult<Page < TransferUserQueryResp>>
     */
    @ApiOperation(value = "工单转派用户名单", notes = "工单转派用户名单")
    @PostMapping("/transfer/user/list")
    public PageResponse<TransferUserQueryResp> workOrderTransferUserList(@RequestBody @Valid TransferUserQueryReq req) {
        return workOrderService.workOrderTransferUserList(req);
    }

    /**
     * 工单转派
     *
     * @param req req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "工单转派", notes = "工单转派")
    @PostMapping("/transfer")
    public CommonResult<?> workOrderTransfer(@RequestBody @Valid WorkOrderTransferReq req) {
        return workOrderService.workOrderTransfer(req);
    }

    /**
     * 工单处理各种下拉选项
     *
     * @param req req
     * @return WorkOrderEnumResp
     */
    @ApiOperation(value = "工单处理各种下拉选项", notes = "工单处理各种下拉选项")
    @PostMapping("/enum/get")
    public WorkOrderEnumResp getWorkOrderEnum(@RequestBody @Valid WorkOrderEnumReq req) {
        return workOrderService.getWorkOrderEnum(req);
    }

    /**
     * 发送工单处理结果Mq
     *
     * @param req req
     */
    @ApiOperation(value = "发送工单处理结果Mq", notes = "发送工单处理结果Mq")
    @PostMapping("/result/msg/send")
    public void sendWorkOrderResultMq(@RequestBody @Valid WorkOrderResultSendReq req) {
        workOrderService.sendWorkOrderResultMq(req);
    }

    /**
     * 创建质检单
     *
     * @param req req
     */
    @ApiOperation(value = "创建质检单", notes = "创建质检单")
    @PostMapping("/quality/create")
    public void qualityCreate(@RequestBody @Valid WorkOrderQualityCreateReq req) {
        workOrderService.qualityCreate(req);
    }

    /**
     * 工单查询
     * @param req req
     * @return ResponseEntity<WorkOrderQueryWorkOrderResp>
     */
    @ApiOperation(value = "工单查询", notes = "工单查询")
    @PostMapping("/queryWorkOrder")
    public ResponseEntity<WorkOrderQueryWorkOrderResp> queryWorkOrder(@RequestBody @Valid WorkOrderDetailReq req) {
        return ResponseEntity.ok().body(workOrderService.queryWorkOrder(req));
    }

    /**
     * 查询凭证
     * @param bpmNo bpmNo
     * @return List<CertificateVO>
     */
    @ApiOperation(value = "查询凭证", notes = "查询凭证")
    @GetMapping("/queryCertificateList")
    public List<CertificateVO> queryCertificateList(@RequestParam("bpmNo") @Valid @NotNull(message = "工单号不能为空") String bpmNo) {
        return workOrderService.queryCertificateList(bpmNo);
    }

    /**
     * 催单
     * @param req req
     * @return CommonResult
     */
    @ApiOperation(value = "催单", notes = "工单查询")
    @PostMapping("/urge")
    public CommonResult urgeOrder(@RequestBody @Valid UrgeWorkOrderReq req) {
        return workOrderService.urgeOrder(req);
    }

}