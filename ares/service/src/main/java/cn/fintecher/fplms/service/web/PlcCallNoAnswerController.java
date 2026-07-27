package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.BizScenesEnum;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CallRecordListResponse;
import cn.fintecher.fplms.service.model.response.CallRecordResponse;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.service.PlcCallNoAnswerService;
import cn.fintecher.fplms.service.service.PlcCallRecordServer;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Objects;

/**
 * @Author feiyang.duan
 * @Date 2021年09月17日
 * @Desc 电话未接听处理
 */
@RestController
@RequestMapping("/api")
@Slf4j
public class PlcCallNoAnswerController {

    @Autowired
    private PlcCallNoAnswerService plcCallNoAnswerService;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private PlcCallRecordServer plcCallRecordServer;
    /**
     * 呼入未接听事件回调
     */
    @PostMapping("call/noAnswer/callback")
    public ResponseEntity<String> dealNoAnswerCallback(@RequestBody CallNoAnswerRequest request) {
        log.info("收到亿迅呼入未接听回调，request请求={}", JSON.toJSONString(request));
        if (StringUtils.isBlank(request.getConnId())) {
            throw new CjjClientException(ErrorResponseConstant.CONN_ID_IS_NULL_CODE,
                    ErrorResponseConstant.CONN_ID_IS_NULL_MSG);
        }
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByConnId(request.getConnId());
        if(ObjectUtil.isNotEmpty(plcCallRecord)){//有connid
            throw new CjjClientException(ErrorResponseConstant.CONN_ID_IS_REPEAT_CODE,
                    ErrorResponseConstant.CONN_ID_IS_REPEAT_MSG);
        }
        if (StringUtils.isBlank(request.getAni())) {
            throw new CjjClientException(ErrorResponseConstant.ANI_IS_NULL_CODE,
                    ErrorResponseConstant.ANI_IS_NULL_MSG);
        }
        if (Objects.isNull(request.getCallType())) {
            throw new CjjClientException(ErrorResponseConstant.CALL_TYPE_IS_NULL_CODE,
                    ErrorResponseConstant.CALL_TYPE_IS_NULL_MSG);
        }
        plcCallNoAnswerService.dealNoAnswerCallback(request);
        return ResponseEntity.ok("成功");
    }

    /**
     * 查询未接听列表
     */
    @PostMapping("call/noAnswer/list")
    public JSONObject queryNoAnswerList(@RequestBody @Valid CallRecordListRequest request, @CurrentOperator UserModel userModel) {
        Page<CallRecordListResponse> page = plcCallNoAnswerService.queryNoAnswerList(request,userModel);
        JSONObject result = new JSONObject();
        result.put("code", 200);
        result.put("message", "成功");
        JSONObject data = new JSONObject();
        data.put("total", page.getTotalElements());
        data.put("data", page.getContent());
        result.put("data", data);
        return result;
    }

    /**
     * 处理没有caseNumber的《回拨》电话
     */
    @PostMapping("call/noAnswer/dealRecallWithoutCaseNumber")
    public JSONObject dealRecallWithoutCaseNumber(@RequestBody DealRecallWithoutCaseNumberRequest request){
        JSONObject result = new JSONObject();
        result.put("code", 200);
        result.put("message", "成功");
        if(StringUtils.isBlank(request.getNoAnswerCallId())){
            return result;
        }
        plcCallNoAnswerService.dealRecallWithoutCaseNumber(request.getNoAnswerCallId());
        return result;
    }


    /**
     * 处理没有caseNumber的《回拨》电话
     */
    @PostMapping("call/noAnswer/getVirtualCode")
    public ResponseEntity<CallRecordResponse> getVirtualCode(@RequestBody NoAnswerGetVirtualCodeRequest request, @CurrentOperator UserModel userModel){
        if (StringUtils.isBlank(request.getCallId())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "noAnswerId不能为空");
        }
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(request.getCallId());
        if (Objects.isNull(plcCallRecord)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "数据不存在");
        }


        AddCallRecordRequest addCallRecordRequest = new AddCallRecordRequest();
        addCallRecordRequest.setCaseNumber(plcCallRecord.getCaseNumber());
        if(plcCallRecord.getContId()!=null){
            addCallRecordRequest.setContId(plcCallRecord.getContId());
        }
        String phone = null;
        if (Objects.equals(plcCallRecord.getCallType(), "2") || Objects.equals(plcCallRecord.getCallType(), "6")) {
            phone = plcCallRecord.getAni();
        } else {
            phone = plcCallRecord.getDnis();
        }
        addCallRecordRequest.setPhoneType("MOBILE");
        addCallRecordRequest.setParamCode(request.getParamCode());
        addCallRecordRequest.setCircuit(request.getCircuit());
        addCallRecordRequest.setContPhone(phone);
        addCallRecordRequest.setBizScenes(BizScenesEnum.CALL_BACK.name());
        addCallRecordRequest.setInboundCallId(request.getCallId());
        addCallRecordRequest.setTelService(request.getTelService());
        addCallRecordRequest.setCircuitType(request.getCircuitType());
        CallRecordResponse callRecordResponse = plcCallRecordServer.saveCallRecordNumber(addCallRecordRequest, userModel);
        return ResponseEntity.ok().body(callRecordResponse);
    }

    /**
     * 根据用户名获取场景
     */
    @GetMapping("call/noAnswer/getScene")
    public String getScene(@CurrentOperator UserModel userModel){

        return plcCallNoAnswerService.getScene(userModel.getUserName());
    }

    /**
     * 呼入未接听事件回调
     * @param request 请求
     * @return 响应结果
     */
    @PostMapping("call/noAnswer/callbackByHecc")
    public ResponseEntity<String> dealNoAnswerCallback(@RequestBody HeccCallNoAnswerRequest request) {
        if (StringUtils.isBlank(request.getConnId())) {
            throw new CjjClientException(ErrorResponseConstant.CONN_ID_IS_NULL_CODE,
                    ErrorResponseConstant.CONN_ID_IS_NULL_MSG);
        }
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByConnId(request.getConnId());
        if(ObjectUtil.isNotEmpty(plcCallRecord)){//有connid
            throw new CjjClientException(ErrorResponseConstant.CONN_ID_IS_REPEAT_CODE,
                    ErrorResponseConstant.CONN_ID_IS_REPEAT_MSG);
        }
        if (StringUtils.isBlank(request.getAni())) {
            throw new CjjClientException(ErrorResponseConstant.ANI_IS_NULL_CODE,
                    ErrorResponseConstant.ANI_IS_NULL_MSG);
        }
        plcCallNoAnswerService.dealNoAnswerHeccCallback(request);
        return ResponseEntity.ok("成功");
    }
}
