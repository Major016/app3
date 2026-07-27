package cn.caijiajia.collectioncore.controller.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.*;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.config.structmap.cycle.PushQualityOrderStructMapper;
import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.domain.exception.cycle.CycleErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.*;
import cn.caijiajia.collectioncore.service.cycle.PushQualityOrderService;
import cn.caijiajia.collectioncore.util.CycleUtil;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@RestController
@RequestMapping("/cycle")
@Api(tags = "推送质检")
@Slf4j
public class PushQualityOrderController {

    @Autowired
    private PushQualityOrderService pushQualityOrderService;

    @Autowired
    private PushQualityOrderStructMapper pushQualityOrderStructMapper;

    @Autowired
    private CycleUtil cycleUtil;

    @PostMapping("/pushRecordingCheck")
    @ApiOperation(value = "经营计划推送录音质检")
    public ResultDto<Object> pushRecordingCheck(@RequestBody @Validated PushQualityOrderRequest pushQualityOrderRequest) {
        ResultDto<Object> resultDto = new ResultDto<>();
        log.info("pushRecordingCheck request body:[{}]", JSON.toJSONString(pushQualityOrderRequest));
        String callId = pushQualityOrderRequest.getCallId();
        String source = pushQualityOrderRequest.getSource();
        PushQualityOrder pushQualityOrder = pushQualityOrderStructMapper.mapPushQualityOrder(pushQualityOrderRequest);
        Map<String, String> userDefinedValues = pushQualityOrderRequest.getUserDefinedValues();
        userDefinedValues.put("source", pushQualityOrderRequest.getSource());
        userDefinedValues.put("callId", pushQualityOrderRequest.getCallId());
        pushQualityOrder.setDataType(QualityDataTypeEnum.AUDIO.getCode());
        pushQualityOrder.setIsManual(Boolean.FALSE);
        pushQualityOrder.setQualityDataId(callId);
        UploadRecordingRequest uploadRecordingRequest = new UploadRecordingRequest();
        boolean isSuccess;
        try {
            //组装质检参数和流水表参数
            if (QualityDataTypeEnum.GENESYS.getCode().equals(source) || QualityDataTypeEnum.DU_YAN.getCode().equals(source) || QualityDataTypeEnum.HECC.getCode().equals(source)) {
                isSuccess = pushQualityOrderService.buildGenesysType(pushQualityOrder, uploadRecordingRequest, userDefinedValues, source);
            } else if (QualityDataTypeEnum.WORK_PHONE.getCode().equals(source)) {
                isSuccess = pushQualityOrderService.buildWorkPhoneType(pushQualityOrder, uploadRecordingRequest, userDefinedValues);
            } else {
                resultDto.setCode(CycleErrorResponseConstant.SOURCE_ERROR_EXCEPTION_CODE);
                resultDto.setMessage(CycleErrorResponseConstant.SOURCE_ERROR_EXCEPTION_MSG);
                return resultDto;
            }
            if (!isSuccess) {
                log.error("callId is not exist[{}]", callId);
                resultDto.setCode(CycleErrorResponseConstant.CALLID_VALID_ERROR_EXCEPTION_CODE);
                resultDto.setMessage(CycleErrorResponseConstant.CALLID_VALID_ERROR_EXCEPTION_MSG);
                return resultDto;
            }
            //落流水表
            Integer result = pushQualityOrderService.addPushQualityOrder(pushQualityOrder);
            if (result <= 0) {
                log.error("pushRecordingCheck add pushQualityOrder error [{}]", JSON.toJSONString(pushQualityOrder));
                resultDto.setCode(CycleErrorResponseConstant.ADD_PUSH_RECORD_EXCEPTION_CODE);
                resultDto.setMessage(CycleErrorResponseConstant.ADD_PUSH_RECORD_EXCEPTION_MSG);
                return resultDto;
            }
            //推送质检
            pushQualityOrderService.recordingCheck(pushQualityOrder, pushQualityOrderRequest.getBizChannel(), uploadRecordingRequest);
        } catch (Exception e) {
            resultDto.setCode(ErrorResponseConstant.SYSTEM_ERROR_CODE);
            resultDto.setMessage(ErrorResponseConstant.SYSTEM_ERROR_MSG);
//            cycleUtil.addExternalCallCompensationLog("", "", JSON.toJSONString(pushQualityOrderRequest), CompensationBeanNameConstant.PUSH_RECORD_COMPENSATION_SERVICE, "");
            log.error("pushRecordingCheck error,request[{}]", JSON.toJSONString(pushQualityOrderRequest), e);
        }
        return resultDto;
    }

    @PostMapping("/pushTextCheck")
    @ApiOperation(value = "经营计划推送文本质检")
    public ResultDto<Object> pushTextCheck(@RequestBody @Validated PushTextCheckRequest pushTextCheckRequest) {
        ResultDto<Object> resultDto = new ResultDto<>();
        log.info("pushTextCheck request body:[{}]", JSON.toJSONString(pushTextCheckRequest));

        String textId = String.valueOf(pushTextCheckRequest.getTextId());
        String textType = pushTextCheckRequest.getTextType();
        //参数校验
        if (!QualityDataTypeEnum.MSG_TYPE.getCode().equals(textType) && !QualityDataTypeEnum.WECHAT_TYPE.getCode().equals(textType)) {
            resultDto.setCode(CycleErrorResponseConstant.TEXT_TYPE_ERROR_EXCEPTION_CODE);
            resultDto.setMessage(CycleErrorResponseConstant.TEXT_TYPE_ERROR_EXCEPTION_MSG);
            return resultDto;
        }
        //必要数据是否完整，快速失败原则
        if (pushQualityOrderService.staffIdIsNull(textId, textType)) {
            return resultDto;
        }

        PushQualityOrder pushQualityOrder = pushQualityOrderStructMapper.mapPushTextCheck(pushTextCheckRequest);
        pushQualityOrder.setQualityDataId(textId);
        Map<String, String> userDefinedValues = pushTextCheckRequest.getUserDefinedValues();
        userDefinedValues.put("textType", textType);
        userDefinedValues.put("textId", textId);
        TextCheckRequest textCheckRequest = TextCheckRequest.builder()
                .category(pushTextCheckRequest.getSessionType())
                .build();
        try {
            //组装质检参数和流水表参数
            boolean isSuccess = pushQualityOrderService.buildTextRequest(pushTextCheckRequest, pushQualityOrder, textCheckRequest, userDefinedValues);
            if (!isSuccess) {
                log.error("textId is not exist[{}]", pushTextCheckRequest.getTextId());
                resultDto.setCode(CycleErrorResponseConstant.TEXTID_VALID_ERROR_EXCEPTION_CODE);
                resultDto.setMessage(CycleErrorResponseConstant.TEXTID_VALID_ERROR_EXCEPTION_MSG);
                return resultDto;
            }
            userDefinedValues.entrySet().removeIf(entry -> StringUtils.isEmpty(entry.getValue()));
            pushQualityOrder.setCustomParam(JSON.toJSONString(userDefinedValues));
            textCheckRequest.setUser_defined_values(userDefinedValues);
            //落流水表
            Integer result = pushQualityOrderService.addPushQualityOrder(pushQualityOrder);
            if (result <= 0) {
                log.error("pushTextCheck add pushQualityOrder error [{}]", JSON.toJSONString(pushQualityOrder));
                resultDto.setCode(CycleErrorResponseConstant.ADD_PUSH_RECORD_EXCEPTION_CODE);
                resultDto.setMessage(CycleErrorResponseConstant.ADD_PUSH_RECORD_EXCEPTION_MSG);
                return resultDto;
            }
            //推送质检
            pushQualityOrderService.textCheck(textCheckRequest, pushTextCheckRequest.getBizChannel(), pushQualityOrder);
        } catch (Exception e) {
            resultDto.setCode(ErrorResponseConstant.SYSTEM_ERROR_CODE);
            resultDto.setMessage(ErrorResponseConstant.SYSTEM_ERROR_MSG);
//            cycleUtil.addExternalCallCompensationLog("", "", JSON.toJSONString(pushTextCheckRequest), CompensationBeanNameConstant.PUSH_TEXT_COMPENSATION_SERVICE, "");
            log.error("pushTextCheck error,request[{}]", JSON.toJSONString(pushTextCheckRequest), e);
        }
        return resultDto;
    }


    @GetMapping("/pushtext/contact_type")
    @ApiOperation(value = "文本质检推送添加联系人类型输入项")
    public String contactType(@RequestParam(value = "textId") String textId, @RequestParam(value = "textType") String textType) {
        log.info("contactType request textId:{};textType:{}", textId, textType);
        return pushQualityOrderService.getContactType(textId, textType);
    }


}
