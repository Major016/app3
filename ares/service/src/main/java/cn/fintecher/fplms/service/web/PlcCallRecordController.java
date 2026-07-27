package cn.fintecher.fplms.service.web;

import cn.caijiajia.callinfrastructure.feignclient.AiCallFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.domain.PlcCallRecordHistory;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.QualityFeignClient;
import cn.fintecher.fplms.service.job.sendmessage.PushQualityMsg;
import cn.fintecher.fplms.service.model.AsrText;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.PlcCallRecordHistoryReposittory;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.service.CallRecordService;
import cn.fintecher.fplms.service.service.CaseInfoSaveService;
import cn.fintecher.fplms.service.service.PlcCallNoAnswerService;
import cn.fintecher.fplms.service.service.PlcCallRecordServer;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The type Plc call record controller.
 *
 * @Author tzl
 * @Date 2021 /6/5 15:28
 * @Desc
 */
@RestController
@RequestMapping("/api/PlcCallRecordController")
@Api(value = "电话流水相关接口")
public class PlcCallRecordController {
    private static final Logger logger = LoggerFactory.getLogger(PlcCallRecordController.class);

    @Autowired
    private PlcCallRecordServer plcCallRecordServer;
    @Autowired
    private CallRecordService callRecordService;
    @Autowired
    private QualityFeignClient qualityFeignClient;
    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Autowired
    private PlcCallRecordHistoryReposittory plcCallRecordHistoryReposittory;

    @Autowired
    private AiCallFeignClient aiCallFeignClient;

    @Autowired
    private CaseInfoSaveService caseInfoSaveService;

    @Autowired
    private PlcCallNoAnswerService plcCallNoAnswerService;

    @Autowired
    private Configs configs;
    /**
     * Save call record response entity.
     *
     * @param addCallRecordRequest the add call record request
     * @param userModel            the user model
     * @return the response entity
     */
    @ApiOperation(value = "新增电话流水", notes = "新增电话流水")
    @PostMapping(value = "/addCaseLegalRecord")
    public ResponseEntity<Void> saveCallRecord(@RequestBody AddCallRecordRequest addCallRecordRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.info("新增电话流水 :{}", addCallRecordRequest);
        logger.info("新增电话流水callId :{}", addCallRecordRequest.getCallId());
        plcCallRecordServer.saveCallRecord(addCallRecordRequest, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * Save call record number response entity.
     *
     * @param addCallRecordRequest the add call record request
     * @param userModel            the user model
     * @return the response entity
     */
    @ApiOperation(value = "查询电话次数", notes = "查询电话次数")
    @PostMapping(value = "/saveCallRecordNumber")
    public ResponseEntity<CallRecordResponse> saveCallRecordNumber(@RequestBody AddCallRecordRequest addCallRecordRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("查询电话次数 :{}", addCallRecordRequest);
        CallRecordResponse callRecordResponse = plcCallRecordServer.saveCallRecordNumber(addCallRecordRequest, userModel);
        return ResponseEntity.ok().body(callRecordResponse);
    }

    /**
     * Gets virtual code.
     *
     * @param request the request
     * @return the virtual code
     */
    @ApiOperation(value = "换取虚拟号码")
    @PostMapping(value = "getVirtualCodeForNoAnswer")
    public ResponseEntity<VirtualCodeResponse> getVirtualCode(@RequestBody AddCallRecordRequest request) {
        if (StringUtils.isBlank(request.getInboundCallId())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "noAnswerId不能为空");
        }
        return ResponseEntity.ok(plcCallRecordServer.getVirtualCodeForNoAnswer(request));
    }


    /**
     * Callinfo response entity.
     *
     * @param request the request
     * @return the response entity
     * @throws Exception the exception
     */
    @ApiOperation(value = "电话回调", notes = "电话回调")
    @PostMapping(value = "/callinfo")
    public ResponseEntity<Void> callinfo(@RequestBody ModifyCallRecordRequest request) throws Exception {
        logger.info("亿讯电话回调 :{}", request);
        String callResult = "2".equals(request.getCallType()) && !request.getCallResult().equals("-3") ?
                null : request.getCallResult();
        request.setCallResult(callResult);
        logger.info("亿讯电话回调调整后数据 :{}", request);
        if(StringUtils.isNotBlank(request.getInboundBusinessCode())){
            request.setBusinessCode(request.getInboundBusinessCode());
        }
        plcCallRecordServer.callinfo(request);
        //调用录音

//        plcCallRecordServer.TakeTheTape(request.getCallUUID());
        return ResponseEntity.ok().build();
    }

    /**
     * Gets agent info by case number.
     *
     * @param caseNumber the case number
     * @return the agent info by case number
     * @throws Exception the exception
     */
    @ApiOperation(value = "根据客户号查坐席信息", notes = "根据客户号查坐席信息")
    @GetMapping(value = "/getAgentInfoByCaseNumber")
    public ResponseEntity<Map<String,String>> getAgentInfoByCaseNumber(@RequestParam String caseNumber) throws Exception {
        return ResponseEntity.ok(caseInfoSaveService.getAgentInfoByCaseNumber(caseNumber));
    }

    /**
     * Gets call record file.
     *
     * @param id       the id
     * @param response the response
     */
    @ApiOperation(value = "流方式下载录音文件", notes = "流方式下载录音文件")
    @PostMapping(value = "/getCallRecordFile")
    public void getCallRecordFile(@RequestBody IdRequest id, HttpServletResponse response) {
        if (Objects.isNull(id)) {
            return;
        }
        logger.debug("流方式下载录音文件Id :{}", id.getId());
        plcCallRecordServer.getCallRecordFileToId(id, response);
    }

    /**
     * Query deal records json object.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the json object
     */
    @ApiOperation(value = "查询已处理进线记录", notes = "查询已处理进线记录")
    @PostMapping("/queryDealRecords")
    public JSONObject queryDealRecords(@RequestBody @Valid CallRecordListRequest request, @CurrentOperator UserModel userModel){
        Page<CallRecordListResponse> pageResult = plcCallRecordServer.queryDealRecords(request, userModel);
        JSONObject response = new JSONObject();
        response.put("code",200);
        response.put("message","成功");
        JSONObject data = new JSONObject();
        data.put("total",pageResult.getTotalElements());
        data.put("data",pageResult.getContent());
        response.put("data",data);
        return response;
    }

    /**
     * Call work phone response entity.
     *
     * @param workPhoneRequest the work phone request
     * @param userModel        the user model
     * @return the response entity
     */
    @ApiOperation(value = "工作手机外呼接口", notes = "工作手机外呼接口")
    @PostMapping(value = "/callWorkPhone")
    public ResponseEntity callWorkPhone(@RequestBody WorkPhoneRequest workPhoneRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        return callRecordService.callWorkPhone(workPhoneRequest, userModel);
    }


    /**
     * Query records url json object.
     *
     * @param recordsUrlReq the records url req
     * @return the json object
     */
    @ApiOperation(value = "查询录音地址接口", notes = "查询录音地址接口")
    @PostMapping(value = "/queryRecordsUrl")
    public JSONObject queryRecordsUrl(@RequestBody QueryRecordsUrlReq recordsUrlReq){
        return callRecordService.queryRecordsUrl(recordsUrlReq.getCallIds());
    }

    /**
     * Query call record for qi response entity.
     *
     * @param callId the call id
     * @return the response entity
     */
    @ApiOperation(value = "查询录音信息接口（质检）", notes = "查询录音信息接口（质检）")
    @GetMapping(value = "/queryCallRecordForQI")
    public ResponseEntity<QICallRecordResponse> queryCallRecordForQI(String callId){
        return ResponseEntity.ok(callRecordService.queryCallRecordForQI(callId));
    }

    /**
     * Query uid by phone response entity.
     *
     * @param phone the phone
     * @return the response entity
     */
    @ApiOperation(value = "手机号查询uid（质检）", notes = "手机号查询uid（质检）")
    @GetMapping(value = "/queryUidByPhone")
    public ResponseEntity<String> queryUidByPhone(String phone){
        return ResponseEntity.ok(callRecordService.queryUidByPhone(phone));
    }

    /**
     * Query call record for qi by call response entity.
     *
     * @param callId the call id
     * @return the response entity
     */
    @ApiOperation(value = "通过callid查询录音信息接口（质检）", notes = "通过callid查询录音信息接口（质检）")
    @GetMapping(value = "/queryCallRecordForQIByCall")
    public ResponseEntity<PushQualityMsg> queryCallRecordForQIByCall(String callId){
        return ResponseEntity.ok(callRecordService.queryCallRecordForQIByCall(callId));
    }

    /**
     * Query asr text result response entity.
     *
     * @param callId   the call id
     * @param callType the call type
     * @return the response entity
     */
    @ApiOperation(value = "通过callid查询录音文本", notes = "通过callid查询录音信息文本")
    @GetMapping(value = "/queryAsrTextResult")
    public ResponseEntity<List<AsrText>> queryAsrTextResult(@RequestParam String callId,@RequestParam String callType){
        AsrTextReq asrTextReq = new AsrTextReq();
        asrTextReq.setCallId(callId);
        if("zcAi".equals(callType)){
            asrTextReq.setCallType("zcAi");
        }else{
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(callId);
            if(plcCallRecord==null){
                PlcCallRecordHistory plcCallRecordHistory = plcCallRecordHistoryReposittory.findFirstByCallIdOrderByCreatedAtDesc(callId);
                if (plcCallRecordHistory!=null){
                    if("aochuang".equals(plcCallRecordHistory.getTelService())){
                        asrTextReq.setCallType("workPhone");
                    }else{
                        asrTextReq.setCallType(plcCallRecordHistory.getTelService());
                    }
                }
            }else{
                if("aochuang".equals(plcCallRecord.getTelService())){
                    asrTextReq.setCallType("workPhone");
                }else{
                    asrTextReq.setCallType(plcCallRecord.getTelService());
                }

            }
        }
        ResultDto<List<AsrText>> resultDto =  qualityFeignClient.asrTextResult(asrTextReq);
        return ResponseEntity.ok(resultDto.getData());
    }

    /**
     * Save ai call record.
     *
     * @param aiCallRecordReq the ai call record req
     * @param userModel       the user model
     */
    @ApiOperation(value = "保存ai话务流水", notes = "保存ai话务流水")
    @PostMapping(value = "/saveAiCallRecord")
    public void saveAiCallRecord(@RequestBody AiCallRecordReq aiCallRecordReq,@ApiIgnore @CurrentOperator UserModel userModel){

        plcCallRecordServer.saveAiCallRecord(aiCallRecordReq,userModel);
    }


    /**
     * Query ai asr text result object.
     *
     * @param aiCallSerial  the ai call serial
     * @param aiServiceType the ai service type
     * @param userModel     the user model
     * @return the object
     */
    @ApiOperation(value = "ai文本数据-asr", notes = "ai文本数据-asr")
    @GetMapping(value = "/queryAiAsrTextResult")
    public Object queryAiAsrTextResult(@RequestParam String aiCallSerial, @RequestParam(value = "aiServiceType", required = false) String aiServiceType,@ApiIgnore @CurrentOperator UserModel userModel){
        if(StringUtils.isNotBlank(aiServiceType)){
            return aiCallFeignClient.supplierAiCaseInfo(aiCallSerial,aiServiceType);
        }else{
            return aiCallFeignClient.aiCaseInfo(aiCallSerial);

        }
    }


    /**
     * Inbound send msg.
     *
     * @param inboundSendMsgReq the inbound send msg req
     * @param userModel         the user model
     */
    @ApiOperation(value = "呼入发送信息", notes = "呼入发送信息")
    @PostMapping(value = "/inboundSendMsg")
    public void inboundSendMsg(@RequestBody InboundSendMsgReq inboundSendMsgReq,@ApiIgnore @CurrentOperator UserModel userModel){

        plcCallNoAnswerService.inboundSendMsg(inboundSendMsgReq,userModel);
    }

    /**
     * 根据客户号查hecc转AI队列信息
     * @param caseNumber
     * @return 队列编号
     */
    @ApiOperation(value = "根据客户号查hecc转AI队列信息", notes = "根据客户号查hecc转AI队列信息")
    @GetMapping(value = "/getHeccAiQueueCodeByCaseNumber")
    public String getHeccAiQueueCodeByCaseNumber(@RequestParam(value = "caseNumber", required = false) String caseNumber){
        return configs.getHeccAiQueueCode();
    }

    /**
     * 根据客户号查hecc坐席信息
     * @param caseNumber
     * @return sting
     */
    @ApiOperation(value = "根据客户号查hecc坐席信息", notes = "根据客户号查hecc坐席信息")
    @GetMapping(value = "/getHeccAgentInfoByCaseNumber")
    public String getHeccAgentInfoByCaseNumber(@RequestParam String caseNumber){
        return caseInfoSaveService.getHeccAgentInfoByCaseNumber(caseNumber);
    }

    /**
     * 根据手机号查hecc外呼信息
     * @param phone
     * @param businessCode
     * @return string
     */
    @ApiOperation(value = "根据手机号查hecc外呼信息", notes = "根据手机号查hecc外呼信息")
    @GetMapping(value = "/getHeccLastAgentByPhone")
    public LastAgentInfoResponse getHeccLastAgentByPhone(@RequestParam String phone,@RequestParam String businessCode){
        return plcCallRecordServer.getHeccLastAgentByPhone(phone,businessCode);
    }
    /**
     * 根据客户号查uid
     * @param caseNumber
     * @return sting
     */
    @ApiOperation(value = "根据客户号查uid", notes = "根据客户号查uid")
    @GetMapping(value = "/getUidByCaseNumber")
    public String getUidByCaseNumber(@RequestParam String caseNumber){
        return caseInfoSaveService.getUidByCaseNumber(caseNumber);
    }


}
