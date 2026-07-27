package cn.caijiajia.themis.controller.workOrder;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.req.CallRecordFileReq;
import cn.caijiajia.aresplus.dto.req.workOrder.TransferUserQueryReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderEnumReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderTransferReq;
import cn.caijiajia.aresplus.dto.resp.workOrder.TransferUserQueryResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderEnumResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderQueryWorkOrderResp;
import cn.caijiajia.aresplus.dto.vo.workOrder.CertificateVO;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.workOrder.WorkOrderService;
import cn.caijiajia.themis.application.utils.FeignClientUtils;
import cn.caijiajia.themis.dto.req.workOrder.*;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderDetailVO;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderHandleRecordVO;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderListVO;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderSensitiveDetailVO;
import feign.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;


/**
 * 工单相关接口
 *
 * @author shijianpeng
 */
@Api(value = "工单相关接口")
@Slf4j
@RestController
@RequestMapping("/work/order")
public class WorkOrderController {
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    /**
     * 工单列表
     *
     * @param req req
     * @return CommonResp<PageResp < WorkOrderListVO>>
     */
    @ResourceAuth(resourceId = 891)
    @ApiOperation(value = "工单列表", notes = "工单列表")
    @PostMapping("/list")
    public CommonResp<PageResp<WorkOrderListVO>> queryWorkOrderList(@RequestBody @Valid WorkOrderListReq req) {
        return CommonResp.ok(workOrderService.queryWorkOrderList(req));
    }

    /**
     * 工单详情
     *
     * @param req req
     * @return CommonResp<WorkOrderDetailVO>
     */
    @ResourceAuth(resourceId = 893)
    @ApiOperation(value = "工单详情", notes = "工单详情")
    @GetMapping("/get")
    public CommonResp<WorkOrderDetailVO> queryWorkOrderDetail(WorkOrderDetailReq req) {
        return CommonResp.ok(workOrderService.queryWorkOrderDetail(req));
    }

    /**
     * 工单处理历史列表
     *
     * @param req req
     * @return CommonResp<PageResp<WorkOrderHandleRecordVO>>
     */
    @ResourceAuth(resourceId = 893)
    @ApiOperation(value = "工单处理历史列表", notes = "工单处理历史列表")
    @PostMapping("/handle/record/list")
    public CommonResp<PageResp<WorkOrderHandleRecordVO>> queryWorkOrderHandleRecord(@RequestBody @Valid WorkOrderHandleListReq req) {
        return CommonResp.ok(workOrderService.queryWorkOrderHandleRecord(req));
    }

    /**
     * 查询号码明文
     *
     * @param req req
     * @return CommonResp<WorkOrderSensitiveDetailVO>
     */
    @ResourceAuth(resourceId = 896)
    @ApiOperation(value = "查询号码明文", notes = "查询号码明文")
    @PostMapping(value = "/mobile/decode")
    public CommonResp<WorkOrderSensitiveDetailVO> decodeContactMobile(@RequestBody @Valid WorkOrderSensitiveDetailReq req) {
        return CommonResp.ok(workOrderService.decodeContactMobile(req));
    }

    /**
     * 工单Uid编辑
     *
     * @param req req
     * @return CommonResp<?>
     */
    @ResourceAuth(resourceId = 1113)
    @ApiOperation(value = "工单Uid编辑", notes = "工单Uid编辑")
    @PostMapping("/uid/update")
    public CommonResp<?> updateOrderUid(@RequestBody @Valid WorkOrderUpdateUidReq req) {
        workOrderService.updateOrderUid(req);
        return CommonResp.ok();
    }

    /**
     * 回复申请
     *
     * @param req req
     * @return CommonResp<?>
     */
    @ResourceAuth(resourceId = 894)
    @ApiOperation(value = "回复申请", notes = "回复申请")
    @PostMapping("/reply")
    public CommonResp<?> replayOrder(@RequestBody @Valid WorkOrderHandleReq req) {
        workOrderService.handleOrder(req);
        return CommonResp.ok();
    }

    /**
     * 工单处理
     *
     * @param req req
     * @return CommonResp<?>
     */
    @ResourceAuth(resourceId = 895)
    @ApiOperation(value = "工单处理", notes = "工单处理")
    @PostMapping("/handle")
    public CommonResp<?> handleOrder(@RequestBody @Valid WorkOrderHandleReq req) {
        workOrderService.handleOrder(req);
        return CommonResp.ok();
    }

    /**
     * 工单转派用户名单
     *
     * @param req req
     * @return CommonResult<Page < TransferUserQueryResp>>
     */
    @ApiOperation(value = "工单转派用户名单", notes = "工单转派用户名单")
    @PostMapping("/transfer/user/list")
    public CommonResp<PageResponse<TransferUserQueryResp>> workOrderTransferUserList(@RequestBody @Valid TransferUserQueryReq req) {
        return CommonResp.ok(workOrderService.workOrderTransferUserList(req));
    }

    /**
     * 工单转派
     *
     * @param req req
     * @return CommonResult<?>
     */
    @ResourceAuth(resourceId = 1112)
    @ApiOperation(value = "工单转派", notes = "工单转派")
    @PostMapping("/transfer")
    public CommonResp<?> workOrderTransfer(@RequestBody @Valid WorkOrderTransferReq req) {
        workOrderService.workOrderTransfer(req);
        return CommonResp.ok("工单转单成功");
    }

    /**
     * 工单处理各种下拉选项
     *
     * @param req req
     * @return WorkOrderEnumResp
     */
    @ApiOperation(value = "工单处理各种下拉选项", notes = "工单处理各种下拉选项")
    @PostMapping("/enum/get")
    public CommonResp<WorkOrderEnumResp> getWorkOrderEnum(@RequestBody @Valid WorkOrderEnumReq req) {
        return CommonResp.ok(workOrderService.getWorkOrderEnum(req));
    }

    /**
     * 下载oss文件
     * @param fileIdEn fileIdEn
     * @param response response
     */
    @ApiOperation("下载oss文件")
    @GetMapping("/download")
    public void download(@RequestParam("fileIdEn") String fileIdEn, HttpServletResponse response) {
        Response clientRes =  systemBasisFeignClient.commonDownloadByFileIdEnWithOss(fileIdEn, FileCategoryEnum.WORK_ORDER_HANDLE_RECORD.getCode());
        FeignClientUtils.feignRes2ServletRes2(clientRes, response);
    }

    /**
     * 工单查询
     * @param request request
     * @return CommonResp<WorkOrderQueryWorkOrderResp>
     */
    @ApiOperation(value = "工单查询", notes = "工单查询")
    @PostMapping("/queryWorkOrder")
    public CommonResp<WorkOrderQueryWorkOrderResp> queryWorkOrder(@RequestBody @Valid cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderDetailReq request) {
        return CommonResp.ok(workOrderService.queryWorkOrder(request));
    }

    /**
     * 获取通话录音文件
     * @param req       req
     * @param response  response
     */
    @ApiOperation(value = "流方式下载录音文件", notes = "流方式下载录音文件")
    @PostMapping(value = "/getCallRecordFile")
    public void getCallRecordFile(@RequestBody CallRecordFileReq req, HttpServletResponse response) {
        workOrderService.getCallRecordFile(req, response);
    }

    /**
     * 查询工单凭证信息
     * @param bpmNo bpmNo
     * @return List<CertificateVO>
     */
    @GetMapping("/queryCertificateList")
    @ApiOperation(value = "查询工单凭证信息", notes = "查询工单凭证信息")
    public List<CertificateVO> queryCertificateList(@RequestParam("bpmNo") String bpmNo) {
        return workOrderService.queryCertificateList(bpmNo);
    }

}
