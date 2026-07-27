package cn.fintecher.fplms.service.web;


import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.WorkPhoneOperateStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.PlcMobileOperationLog;
import cn.fintecher.fplms.entity.domain.QCaseApplyRecord;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.dto.PlcCaseApplyRecordDto;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.CaseApplyRecordRepository;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.repository.PlcMobileOperationLogRepository;
import cn.fintecher.fplms.service.service.CaseApplyRecordService;
import cn.fintecher.fplms.service.service.WorkPhoneService;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.*;

/**
 * 工作手机
 * @author duanchengmin
 * @version 1.0
 */
@RestController
@RequestMapping("/api/workPhone")
@Api(value = "工作手机")
public class WorkPhoneController {
    private static final Logger log = LoggerFactory.getLogger(WorkPhoneController.class);

    @Autowired
    private CollectionengineFeignClient collectionengineFeignClient;

    @Autowired
    private MobileAccountRepository mobileAccountRepository;

    @Autowired
    private Configs configs;

    @Autowired
    private CaseApplyRecordService caseApplyRecordService;

    @Autowired
    private PlcMobileOperationLogRepository plcMobileOperationLogRepository;

    @Autowired
    private CaseApplyRecordRepository caseApplyRecordRepository;

    @Autowired
    private WorkPhoneService workPhoneService;

    /**
     * 切换工作手机卡槽
     * <p>在双卡双待场景下，切换当前使用的 SIM 卡槽</p>
     *
     * @param req 切换请求，包含目标卡槽编号
     * @param userModel 当前操作用户信息
     * @return 切换结果，包含当前卡槽和两个卡槽的手机号
     */
    @PostMapping("/changeSimSlot")
    @ApiOperation(value = "changeSimSlot", notes = "更换工作手机卡槽")
    public CommonResult changeSimSlot(@RequestBody ChangeWorkPhoneSimSlotReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        ChangeWorkPhoneSimSlotResp resp = workPhoneService.changeSimSlot(userModel, req.getTargetSimSlot());
        return new CommonResult(true, 200, resp);
    }


    /**
     * 关机/重启
     * @param shutDownOrRestartReq
     * @param userModel
     * @return
     * @throws Exception
     */
    @PostMapping("/operate")
    @ApiOperation(value = "shutDownOrRestart", notes = "关机/重启")
    public CommonResult shutDownOrRestart(@RequestBody ShutDownOrRestartReq shutDownOrRestartReq ,@ApiIgnore @CurrentOperator UserModel userModel) {

        //功能是否启用
        String isUsed=configs.getWorkPphoneShutdownRestartUsedKey();
        if(StringUtils.isNotBlank(isUsed) && "false".equals(isUsed)){
            throw new CjjClientException(1000200,"功能暂未开启，敬请期待！");
        }
        String deviceId = null;
        MobileAccount mobileAccount = mobileAccountRepository.findmobileAccountByStaffUserName(userModel.getUserName());
        if (mobileAccount != null) {
            deviceId = mobileAccount.getDeviceId();
        }
        if(StringUtils.isBlank(deviceId)){
            throw new CjjClientException(1000201,"您的工作手机已经解绑，请联系管理员！");
        }
        Map<String, Object> facts=new HashMap<>();
        Map<String,String> outPut=new HashMap<>();
        RunBizFlowReq request=new RunBizFlowReq();
        facts.put("operator",userModel.getUserName());
        facts.put("workPhoneNumber",userModel.getWorkPhoneNumber());
        facts.put("deviceId",deviceId);
        facts.put("operatTime", DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
        facts.put("reason", shutDownOrRestartReq.getReason());
        facts.put("workPhoneOpType", shutDownOrRestartReq.getWorkPhoneOpType());
        request.setFacts(facts);
        String bizKey=configs.getWorkPphoneShutdownRestartKey();
        if(StringUtils.isBlank(bizKey)){
            throw new CjjClientException(1000201,"未配置执行流程Key！请联系管理员");
        }
        request.setBizKey(bizKey);
        String uuid=UUID.randomUUID().toString();
        request.setBizSerial(uuid);
        request.setTenant(Tenant.SHUHE.getCode());
        request.setUid(uuid);
        RunBizFlowResp runBizFlowResp=null;
        try {
            log.info("工作手机关机重启策略请求参数param:{}",request);
            runBizFlowResp=collectionengineFeignClient.runBizFlow(request);
            log.info("工作手机关机重启策略请求result:{}",runBizFlowResp);
        } catch (Exception e) {
            log.error("error", e);
            throw new CjjClientException(1000202,"关机或者重启决策异常");
        }
        if (runBizFlowResp != null && runBizFlowResp.getCode()==200 && Objects.nonNull(runBizFlowResp.getFacts()) && Objects.nonNull(runBizFlowResp.getFacts().get("OUTPUT"))) {
            outPut=(Map<String,String>)runBizFlowResp.getFacts().get("OUTPUT");
            if(outPut.get("workPhoneExecResult").equals("N")){
                //执行未通过，不允许关机或者重启，返回结果
                throw new CjjClientException(Integer.valueOf(outPut.get("workPhoneExecCode")),outPut.get("workPhoneExecMsg"));
            }else{
                //执行通过，填加关机重启记录
                PlcMobileOperationLog plcMobileOperationLog=this.buildOperateLog(shutDownOrRestartReq,userModel,deviceId);
                plcMobileOperationLog.setMobileNumber(shutDownOrRestartReq.getWorkPhoneNumber());
                // 可以关机或者重启，发起审批流程
                ApplyCategory applyCategory = ApplyCategory.WORK_PHONE_SHUTDOWN_OR_RESTART;
                CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
                caseApplyRecordCommonRequest.setApplyCategory(applyCategory);
                caseApplyRecordCommonRequest.setApplyCategoryType("4");
                caseApplyRecordCommonRequest.setApplyDescription(shutDownOrRestartReq.getReason());
                ApplyResponse applyResponse = caseApplyRecordService.createApproval(caseApplyRecordCommonRequest, userModel);
                String applyNo = applyResponse.getApplyNo();
                plcMobileOperationLog.setApplyNo(applyNo);
                plcMobileOperationLog.setCreatedAt(new Date());
                plcMobileOperationLog.setUpdatedAt(new Date());
                plcMobileOperationLogRepository.save(plcMobileOperationLog);
                caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
                log.info("用户成功提交工作手机关机重启申请,applyNo={}", applyResponse.getApplyNo());
                return new CommonResult(Boolean.TRUE,200,applyNo);
            }

        }
        return null;
    }

    /**
     * 构建信息
     * @param shutDownOrRestartReq
     * @param userModel
     * @param deviceId
     * @return
     */
    public PlcMobileOperationLog buildOperateLog(ShutDownOrRestartReq shutDownOrRestartReq,UserModel userModel,String deviceId){
        PlcMobileOperationLog plcMobileOperationLog=new PlcMobileOperationLog();
        plcMobileOperationLog.setBizId(UUID.randomUUID().toString());
        plcMobileOperationLog.setOperatorId(userModel.getUserId());
        plcMobileOperationLog.setChannel("ARES");
        plcMobileOperationLog.setDeviceId(deviceId);
        plcMobileOperationLog.setOperatorUserName(userModel.getUserName());
        plcMobileOperationLog.setReason(shutDownOrRestartReq.getReason());
        plcMobileOperationLog.setStatus(WorkPhoneOperateStatus.INIT.name());
        plcMobileOperationLog.setSupplier("AOCHUANG");
        plcMobileOperationLog.setType(shutDownOrRestartReq.getWorkPhoneOpType());
        return plcMobileOperationLog;
    }

    /**
     * 查询所有移动设备的信息。
     *
     * 本函数旨在获取系统中所有被识别为移动设备的详细信息。移动设备在这里特指手机、平板等可携带的电子设备。
     * 通过调用此函数，可以获取一个包含所有移动设备的响应对象，进一步从中提取所需信息。
     *
     * @return QueryAllMobileResponse 对象，包含查询结果的详细信息。
     */
    @PostMapping("/queryAllMobileDevice")
    @ApiOperation(value = "queryAllMobileDevice", notes = "查询所有工作手机设备")
    public QueryAllMobileResponse queryAllMobileDevice() {
        List<String>  deviceIds=mobileAccountRepository.queryAllDeviceIds();
        return new QueryAllMobileResponse(200,"SUCCESS",deviceIds);
    }

    /**
     * 批量查询停电或重启申请记录
     *
     * @param shutDownOrRestartBatchQueryReq 包含停电或重启申请号的请求体
     * @return 返回包含停电或重启申请记录的响应体
     */
    @ApiOperation(value = "批量关机重启查询", notes = "批量关机重启查询")
    @PostMapping(value = "/verifyInfos")
    public ResponseEntity<List<PlcCaseApplyRecordDto>> batcheQueryByApplyNos(@RequestBody ShutDownOrRestartBatchQueryReq shutDownOrRestartBatchQueryReq) {
        BooleanBuilder query = new BooleanBuilder();
        List<PlcCaseApplyRecordDto> plcCaseApplyRecordDtos=new ArrayList<>();
        query.and(QCaseApplyRecord.caseApplyRecord.applyNo.in(shutDownOrRestartBatchQueryReq.getApplyNos()));
        Iterable<CaseApplyRecord> iterable = caseApplyRecordRepository.findAll(query);
        if(iterable.iterator().hasNext()){
            IterableUtils.toList(iterable).stream().forEach(x->{
                PlcCaseApplyRecordDto plcCaseApplyRecordDto=new PlcCaseApplyRecordDto();
                plcCaseApplyRecordDto.setApplyNo(x.getApplyNo());
                plcCaseApplyRecordDto.setApplyDescription(x.getApplyDescription());
                plcCaseApplyRecordDto.setApplyRealName(x.getApplyRealName());
                plcCaseApplyRecordDto.setMobileAccount(mobileAccountRepository.findmobileAccountByRealName(x.getApplyRealName()));
                plcCaseApplyRecordDto.setType(plcMobileOperationLogRepository.queryPlcMobileOperationLogByApplyNo(x.getApplyNo()).getType());
                plcCaseApplyRecordDto.setApplyTime(DateUtils.convert2Str(x.getCreatedAt(),DateUtils.YMDHMS2));
                plcCaseApplyRecordDtos.add(plcCaseApplyRecordDto);
            });
        }
        return ResponseEntity.ok(plcCaseApplyRecordDtos);
    }

    /**
     * 发送短信模拟请求。
     *
     * 该方法用于接收并处理模拟发送短信的请求。通过解析请求体中的信息和当前操作用户的上下文，
     * 来模拟短信的发送过程。此方法主要用于测试或模拟环境下，验证短信发送功能的正确性和流程的完整性。
     *
     * @param simSendMsgReq 包含模拟发送短信所需信息的请求对象。
     * @param userModel 当前操作的用户模型，用于权限验证和日志记录。
     * @return 返回处理结果的响应体，包含成功与否的信息。
     */
    @ApiOperation(value = "封卡测试发起", notes = "封卡测试发起")
    @PostMapping(value = "/simSendMsg")
    public ResponseEntity<String> simSendMsg(@RequestBody SimSendMsgReq simSendMsgReq,@CurrentOperator UserModel userModel) {
        workPhoneService.simSendMsg(simSendMsgReq,userModel);
        return ResponseEntity.ok("success");
    }

    /**
     * 发送模板消息。
     *
     * 通过此接口，可以向指定用户发送预定义的模板消息。模板消息是一种预先配置好的消息格式，
     * 可以通过替换模板中的变量来实现个性化消息推送，常用于订单通知、活动推广等场景。
     *
     * @param tmpltSendMsgReq 包含模板消息发送所需信息的请求对象。
     * @param userModel 当前操作用户的模型，用于权限验证和日志记录。
     * @return 返回 ResponseEntity 对象，包含操作结果和HTTP状态码。
     */
    @ApiOperation(value = "模版测试发起", notes = "模版测试发起")
    @PostMapping(value = "/tmpltSendMsg")
    public ResponseEntity<String> tmpltSendMsg(@RequestBody TmpltSendMsgReq tmpltSendMsgReq,@CurrentOperator UserModel userModel) {
        workPhoneService.tmpltSendMsg(tmpltSendMsgReq,userModel);
        return ResponseEntity.ok("success");
    }


    /**
     * 查询模板发送列表
     *
     * @param userModel 当前操作用户的信息
     * @return ResponseEntity 包含模板发送列表的响应体，其中List<TmpltSendListResponse>是具体的发送列表数据
     */
    @ApiOperation(value = "模版测试发起记录", notes = "模版测试发起记录")
    @PostMapping(value = "/tmpltSendList")
    public ResponseEntity<List<TmpltSendListResponse>> tmpltSendList(@CurrentOperator UserModel userModel) {

        return ResponseEntity.ok(workPhoneService.tmpltSendList(userModel));
    }

    /**
     * 查询模板接收列表。
     *
     * @param userModel 当前操作用户的信息。
     * @return ResponseEntity 包含模板接收列表的响应体，列表类型为TmpltReceiveListResponse。
     */
    @ApiOperation(value = "模版测试接收记录", notes = "模版测试接收记录")
    @GetMapping(value = "/tmpltReceiveList")
    public ResponseEntity<List<TmpltReceiveListResponse>> tmpltReceiveList(@CurrentOperator UserModel userModel) {

        return ResponseEntity.ok(workPhoneService.tmpltReceiveList(userModel));
    }

    /**
     * 检查当前操作用户是否被暂停使用。
     *
     * 本方法通过接收当前操作用户的模型信息，判断该用户是否处于暂停使用状态。
     * 如果用户被暂停使用，将返回相应的提示信息；否则，允许操作继续进行。
     *
     * @param userModel 当前操作用户的模型对象，包含用户的详细信息。
     * @return 如果用户被暂停使用，返回包含错误信息的响应实体；否则，返回空的响应实体。
     */
    @ApiOperation(value = "是否封停", notes = "是否封停")
    @GetMapping(value = "/isSuspend")
    public ResponseEntity<Map<String,Object>> isSuspend(@CurrentOperator UserModel userModel) {

        return ResponseEntity.ok(workPhoneService.isSuspend(userModel));
    }



}
