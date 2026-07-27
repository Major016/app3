package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.req.workOrder.*;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderEnumResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderQueryWorkOrderResp;
import cn.caijiajia.aresplus.dto.vo.workOrder.CertificateVO;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderDetailVO;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderHandleRecordVO;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.oaplus.feignclient.OaplusAwsbpmFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.bo.QueryWorkOrderHistoryBo;
import cn.fintecher.fplms.common.bo.WorkOrderQueryWorkOrderBo;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgStatus;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.PlcWorkOrder;
import cn.fintecher.fplms.entity.domain.QPlcWorkOrder;
import cn.fintecher.fplms.service.job.WorkOrderExpireJob;
import cn.fintecher.fplms.service.job.schedulejob.SendWorkOrderMessageJob;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.model.result.ResEntity;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.repository.PlcWorkOrderRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.service.WorkOrderService;
import cn.fintecher.fplms.service.utils.FeignClientUtils;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import feign.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/**
 * 工单相关接口
 *
 * @Auther: gufeng
 * @Description: 工单相关接口
 * @Date: 19 :08 2022/03/01
 */
@RestController
@RequestMapping("/api/workOrder")
@Api(value = "工单相关")
public class WorkOrderController {
    /**
     * The Oaplus awsbpm feign client.
     */
    @Autowired
    OaplusAwsbpmFeignClient oaplusAwsbpmFeignClient;
    /**
     * The Work order service.
     */
    @Autowired
    WorkOrderService workOrderService;
    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private MsgNoticeRepository msgNoticeRepository;

    @Autowired
    private PlcWorkOrderRepository plcWorkOrderRepository;
    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;
    @Autowired
    private SystemBasisFeignClient systemBasisFeignClient;


    /**
     * Launch work order common result.
     *
     * @param request the request
     * @return the common result
     * @throws Exception the exception
     */
    @PostMapping("/launchWorkOrder")
    @ApiOperation(value = "发起工单", notes = "发起工单")
    public CommonResult launchWorkOrder(@RequestBody WorkOrderRequest request) throws Exception {
        CommonResult result = workOrderService.launchOrder(request);
        sendMessageNew(request);
        return result;
    }

    private void sendMessageNew(WorkOrderRequest request){
        Optional<PlcWorkOrder> one = plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(request.getBpmNo()));
        if(one.isPresent()){//工单存在且为（工单状态 0:待分配 1:待处理,2:处理中,3:已过期,4:已完成,5:已踢退） -- 1时 发送消息
            Integer orderStatus = one.get().getOrderStatus();
            if(orderStatus==1){// 1:待处理
                MsgNotice msgNotice = new MsgNotice();
                msgNotice.setUid(one.get().getUid());
                msgNotice.setCaseNumber(one.get().getCustNo());
                msgNotice.setMsgName(NoticeMsgName.RECEIVE_NEWORDER);//收到新工单
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                //{任务摘要}-{工单编号}-{工单创建时间}，请及时处理！
                if(ObjectUtil.isNotEmpty(one.get().getTaskType())){
                    msgNotice.setMsgContent(workOrderService.getTaskTypeDesc(one.get().getTaskType())+"-"+one.get().getBpmNo()+"-"+sdf.format(one.get().getCreatedAt())+",请及时处理！");
                }else{
                    msgNotice.setMsgContent("null -"+one.get().getBpmNo()+"-"+sdf.format(one.get().getCreatedAt())+",请及时处理！");
                }
                msgNotice.setUserId(one.get().getOperatorId());
                msgNotice.setMsgType(NoticeMsgType.WORKORDER_PROCESSING);//工单处理
                msgNotice.setCreatedAt(new Date());
                msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
                msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
                msgNotice.setUpdatedAt(new Date());
                msgNotice.setCreatedAt(new Date());
                msgNotice.setIsDelete(0);
                msgNotice.setNoticeTime(new Date());
                msgNoticeRepository.save(msgNotice);
                msgNoticeService.sendWebsocketMsg(msgNotice);
            }
        }
    }


    /**
     * Handle order common result.
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<?>
     */
    @PostMapping("/handleOrder")
    @ApiOperation(value = "工单处理", notes = "工单处理")
    public cn.caijiajia.aresplus.dto.resp.CommonResult<?> handleOrder(@RequestBody WorkOrderRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return workOrderService.handleOrder(req, userModel);
    }

    /**
     * Handle work order common result.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the common result
     */
    @PostMapping("/handleWorkOrder")
    @ApiOperation(value = "投诉安抚工单处理", notes = "投诉安抚工单处理")
    public cn.caijiajia.aresplus.dto.resp.CommonResult<?> handleWorkOrder(@RequestBody WorkOrderRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        return workOrderService.handleWorkOrder(request,userModel);
    }

    /**
     * Query bpm certificate list list.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the list
     * @throws IOException the io exception
     */
    @GetMapping("/queryBpmCertificateList")
    @ApiOperation(value = "查询bpm工单凭证信息", notes = "查询bpm工单凭证信息")
    public List<CertificateResponse> queryBpmCertificateList( Certificate request,@ApiIgnore @CurrentOperator UserModel userModel) throws IOException {
        HashMap<String, String> param = new HashMap<>();
        param.put("orderNo", request.getBpmNo());
        param.put("processKey", "collect_circulat_workorder");
        String result = oaplusAwsbpmFeignClient.getString("shuhegroup.files.orderNo", param);
        List<CertificateResponse> certificateResponses = JSONArray.parseArray(result, CertificateResponse.class);
        return certificateResponses;
    }


    /**
     * Send user list.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the list
     * @throws Exception the exception
     */
    @GetMapping("/queryCertificateList")
    @ApiOperation(value = "查询工单凭证信息", notes = "查询工单凭证信息")
    public List<CertificateVO> sendUser(Certificate request, @ApiIgnore @CurrentOperator UserModel userModel) throws Exception {
        return aresPlusFeignClient.queryCertificateList(request.getBpmNo());
//        return workOrderService.queryBpmCertificateList(request);

    }


    /**
     * Query work order list page.
     *
     * @param request   the request
     * @param pageable  the pageable
     * @param userModel the user model
     * @return the page
     */
    @ApiOperation(value = "工单列表查询", notes = "工单列表查询")
    @GetMapping("/queryWorkOrderList")
    public Page<WorkOrderQueryWorkOrderBo> queryWorkOrderList(QueryWorkOrderListRequest request , Pageable pageable, @ApiIgnore @CurrentOperator UserModel userModel) {
        return workOrderService.queryWorkOrderList(request, pageable, userModel);
    }

    /**
     * 工单详情
     *
     * @param req req
     * @return CommonResp<WorkOrderDetailVO>
     */
    @ApiOperation(value = "工单详情", notes = "工单详情")
    @GetMapping("/get")
    public WorkOrderDetailVO queryWorkOrderDetail(WorkOrderDetailReq req) {
        return aresPlusFeignClient.queryWorkOrderDetail(req);
    }

    /**
     * Query work order query work order response.
     *
     * @param bpmNo the bpm no
     * @return the query work order response
     */
    @ApiOperation(value = "客服工单处理信息查询", notes = "客服工单处理信息查询")
    @GetMapping("/queryWorkOrderHandle")
    public QueryWorkOrderResponse queryWorkOrder(@RequestParam("bpmNo") @Valid @NotNull(message = "工单号不能为空") String bpmNo) {
        return workOrderService.queryWorkOrder(bpmNo);
    }

    /**
     * Query transfer user page.
     *
     * @param request  the request
     * @param pageable the pageable
     * @return the page
     */
    @ApiOperation(value = "工单转派用户名单", notes = "工单转派用户名单")
    @GetMapping("/queryTransferUser")
    public Page<QueryTransferUserResponse> queryTransferUser(QueryTransferUserRequest request, Pageable pageable) {
        return workOrderService.queryTransferUser(request, pageable);
    }

    /**
     * Order transfer res entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the res entity
     */
    @ApiOperation(value = "工单转派", notes = "工单转派")
    @PostMapping("/orderTransfer")
    public ResEntity orderTransfer(@RequestBody @Valid OrderTransferRequest request,  @ApiIgnore @CurrentOperator UserModel userModel) {
        workOrderService.orderTransfer(request, userModel);
        return new ResEntity();
    }


    /**
     * Query work order history page.
     *
     * @param uid      the uid
     * @param pageable the pageable
     * @return the page
     */
    @ApiOperation(value = "历史工单详情查询", notes = "历史工单详情查询")
    @GetMapping("/queryWorkOrderHistory")
    public Page<QueryWorkOrderHistoryBo> queryWorkOrderHistory(@RequestParam("uid") @Valid @NotNull(message = "uid不能为空") String uid, Pageable pageable) {
        return workOrderService.queryWorkOrderHistory(uid, pageable);
    }

    /**
     * Audit work order res entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the res entity
     */
    @ApiOperation(value = "审批工单", notes = "审批工单")
    @PostMapping("/auditWorkOrder")
    public ResEntity auditWorkOrder(@RequestBody @Valid AuditWorkOrderRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        workOrderService.auditWorkOrder(request, userModel);
        workOrderService.tryAfterAuditWorkOrder(request, userModel);
        return new ResEntity();
    }

    /**
     * Decode contact response entity.
     *
     * @param httpServletRequest the http servlet request
     * @param bpmNo              the bpm no
     * @param stopMobile         the stop mobile
     * @param userModel          the user model
     * @return the response entity
     */
    @ApiOperation(value = "查询停催号码明文", notes = "查询停催号码明文")
    @GetMapping(value = "/decodeContact")
    public ResponseEntity<String> decodeContact(HttpServletRequest httpServletRequest,@RequestParam("bpmNo") String bpmNo,
                                                @RequestParam("stopMobile") String stopMobile, @ApiIgnore @CurrentOperator UserModel userModel) {
        String phoneNum = workOrderService.oneContacts(bpmNo, stopMobile,userModel,httpServletRequest);
        return ResponseEntity.ok().body(phoneNum);
    }

    /**
     * Save call record number call record response.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the call record response
     */
    @ApiOperation(value = "客服工单号码转换虚拟号", notes = "客服工单号码转换虚拟号")
    @PostMapping("/saveCallRecordNumber")
    public CallRecordResponse saveCallRecordNumber(@RequestBody WorkOrderAddCallRecordRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        return workOrderService.saveCallRecordNumber(request, userModel);
    }

    /**
     * Update bpm status string.
     *
     * @param request the request
     * @return the string
     */
    @ApiOperation(value = "更新工单", notes = "更新工单")
    @PostMapping("/updateBpmStatus")
    public String updateBpmStatus(@RequestBody WorkOrderAddCallRecordRequest request) {
        HashMap<String,String> param = new HashMap<>();
        param.put("orderId",request.getBpmNo() );
        param.put("updateTime",String.valueOf(System.currentTimeMillis()));
        param.put("orderStatus", "已完成");
        param.put("operator", "张三");
        param.put("result","同意" );
        return oaplusAwsbpmFeignClient.postString("bo.update.extend",param);
    }


    /**
     * Query work order response entity.
     *
     * @param request the request
     * @return the response entity
     */
    @ApiOperation(value = "工单查询", notes = "工单查询")
    @GetMapping("/queryWorkOrder")
    public ResponseEntity<WorkOrderQueryWorkOrderResp> queryWorkOrder(QueryWorkOrderListRequest request) {
        WorkOrderDetailReq req = new WorkOrderDetailReq();
        req.setBpmNo(request.getBpmNo());
        return aresPlusFeignClient.queryWorkOrder(req);
    }

    /**
     * Edit work order response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    @ApiOperation(value = "工单编辑", notes = "工单编辑")
    @PostMapping("/editWorkOrder")
    public ResponseEntity<Void> editWorkOrder(@RequestBody EditWorkOrderRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        workOrderService.editWorkOrder(request, userModel);
        return ResponseEntity.ok().body(null);
    }

    /**
     * Query contact person response entity.
     *
     * @param bpmNo     the bpm no
     * @param userModel the user model
     * @return the response entity
     */
    @ApiOperation(value = "获取客户联系人", notes = "获取客户联系人")
    @GetMapping(value = "/queryContactPerson")
    public ResponseEntity<List<QueryContactPersonResponse>> queryContactPerson(@RequestParam("bpmNo") String bpmNo, @ApiIgnore @CurrentOperator UserModel userModel) {
        List<QueryContactPersonResponse> contactPersonResponse = workOrderService.queryContactPerson(bpmNo, userModel);
        return ResponseEntity.ok().body(contactPersonResponse);
    }

    /**
     * Deletestop mobile response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    @ApiOperation(value = "删除工单停催号码", notes = "删除工单停催号码")
    @PostMapping("/deletestopMobile")
    public ResponseEntity<Void> deletestopMobile(@RequestBody DeleteStopMobileRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        workOrderService.deletestopMobile(request, userModel);
        return ResponseEntity.ok().body(null);
    }

    /**
     * Urge order common result.
     *
     * @param request the request
     * @return the common result
     */
    @ApiOperation(value = "工单催办", notes = "工单催办")
    @PostMapping("/urgeOrder")
    public CommonResult urgeOrder(@RequestBody UrgeWorkOrderRequest request) {
        return workOrderService.urgeOrder(request);
    }

    @ApiOperation(value = "新工单催办", notes = "工单催办")
    @PostMapping("/newUrgeOrder")
    public CommonResult urgeOrder(@RequestBody UrgeWorkOrderReq request) {
        try{
            cn.caijiajia.aresplus.dto.resp.CommonResult commonResult = aresPlusFeignClient.urgeOrder(request);
            return new CommonResult(commonResult.isSuccess(),commonResult.getCode(),commonResult.getMsg());
        }catch (CjjClientException ex){
            return new CommonResult(false,201,ex.getMessage());
        } catch (Exception e) {
            return new CommonResult(false,201,"工单催办发起异常");
        }
    }

    /**
     * Query work order list response entity.
     *
     * @param request  the request
     * @param pageable the pageable
     * @return the response entity
     */
    @ApiOperation(value = "客服列表查询", notes = "工单列表查询")
    @GetMapping("/queryWorkOrderInfo")
    public ResponseEntity<Page<WorkOrderQueryWorkOrderBo>> queryWorkOrderList(QueryWorkOrderListRequest request , Pageable pageable) {
        Page<WorkOrderQueryWorkOrderBo> workOrderQueryWorkOrderBos = workOrderService.queryWorkOrderListByInfo(request, pageable);
        return ResponseEntity.ok().body(workOrderQueryWorkOrderBos);
    }

    /**
     * Decode contact mobile response entity.
     *
     * @param httpServletRequest the http servlet request
     * @param bpmNo              the bpm no
     * @param userModel          the user model
     * @return the response entity
     */
    @ApiOperation(value = "查询停催号码明文", notes = "查询停催号码明文")
    @GetMapping(value = "/decodeContactMobile")
    public ResponseEntity<String> decodeContactMobile(HttpServletRequest httpServletRequest,@RequestParam("bpmNo") String bpmNo,
                                               @ApiIgnore @CurrentOperator UserModel userModel) {

        String phoneNum = workOrderService.decodeContactMobile(bpmNo, userModel,httpServletRequest);
        return ResponseEntity.ok().body(phoneNum);
    }

    /**
     * 工单作废
     *
     * @param request   WorkOrderCancelReq
     * @param userModel userModel
     * @return ResponseEntity response entity
     */
    @ApiOperation(value = "工单作废", notes = "工单作废")
    @PostMapping("/orderCancel")
    public ResponseEntity orderCancel(@RequestBody @Valid WorkOrderCancelReq request, @ApiIgnore @CurrentOperator UserModel userModel) {
        aresPlusFeignClient.orderCancel(request, userModel.getToken());
        return ResponseEntity.ok().body("工单作废");
    }

    /**
     * 工单处理各种下拉选项
     *
     * @param req req
     * @return WorkOrderEnumResp
     */
    @ApiOperation(value = "工单处理各种下拉选项", notes = "工单处理各种下拉选项")
    @PostMapping("/enum/get")
    public ResponseEntity<WorkOrderEnumResp> getWorkOrderEnum(@RequestBody @Valid WorkOrderEnumReq req) {
        return ResponseEntity.ok().body(aresPlusFeignClient.getWorkOrderEnum(req));
    }

    /**
     * 创建质检单
     *
     * @param bpmNo bpmNo
     * @return ResponseEntity<?>
     */
    @ApiOperation(value = "创建质检单", notes = "创建质检单")
    @GetMapping("/quality/create")
    public ResponseEntity<?> qualityCreate(@RequestParam(value = "bpmNo") String bpmNo) {
        workOrderService.qualityCreate(bpmNo);
        return ResponseEntity.ok().body("质检单创建成功");
    }

    /**
     * 工单处理历史列表
     *
     * @param req req
     * @return ResponseEntity<cn.caijiajia.aresplus.dto.common.PageResponse<WorkOrderHandleRecordVO>>
     */
    @ApiOperation(value = "工单处理历史列表", notes = "工单处理历史列表")
    @PostMapping("/handle/record/list")
    public ResponseEntity<cn.caijiajia.aresplus.dto.common.PageResponse<WorkOrderHandleRecordVO>> queryWorkOrderHandleRecord(@RequestBody @Valid WorkOrderHandleListReq req) {
        return ResponseEntity.ok().body(aresPlusFeignClient.queryWorkOrderHandleRecord(req));
    }

    /**
     * 下载oss文件
     * @param fileIdEn fileIdEn
     */
    @ApiOperation("下载oss文件")
    @GetMapping("/download")
    public void download(@RequestParam("fileIdEn") String fileIdEn, HttpServletResponse response) {
        Response clientRes =  systemBasisFeignClient.commonDownloadByFileIdEnWithOss(fileIdEn, FileCategoryEnum.WORK_ORDER_HANDLE_RECORD.getCode());
        FeignClientUtils.feignRes2ServletRes2(clientRes, response);
    }

}
