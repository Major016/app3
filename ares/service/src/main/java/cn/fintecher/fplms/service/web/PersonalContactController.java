package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PlcMultiCallTask;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.PersonalContactResponse;
import cn.fintecher.fplms.service.model.response.PhoneTypeRoleResponse;
import cn.fintecher.fplms.service.model.response.PlcMultiCallInfoResponse;
import cn.fintecher.fplms.service.repository.PlcMultiCallTaskRepository;
import cn.fintecher.fplms.service.service.MultiCallService;
import cn.fintecher.fplms.service.service.PersonalContactService;
import cn.fintecher.fplms.service.service.enums.MultiCallTaskStatusEnum;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Personal contact controller.
 *
 * @author kounn
 * @date 2021 /9/26
 * @Description
 */
@RestController
@RequestMapping("/api/personalContactController")
@Api(value = "客户联系人相关接口")
public class PersonalContactController {

    @Autowired
    private MultiCallService personalContactService;

    @Autowired
    private MultiCallService multiCallService;

    @Autowired
    private PersonalContactService contactService;
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcMultiCallTaskRepository plcMultiCallTaskRepository;

    /**
     * 一键外呼发起
     *
     * @param personalPhoneRequest the personal phone request
     * @param userModel            the user model
     * @return response entity
     */
    @ApiOperation(value = "根据客户号集合和号码类型集合筛选可拨打号码", notes = "根据客户号集合和号码类型集合筛选可拨打号码")
    @PostMapping(value = "/findPersonalPhone")
    public ResponseEntity<Map<String, Object>> findPersonalPhone(@RequestBody PersonalPhoneRequest personalPhoneRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        if (CollectionUtils.isEmpty(personalPhoneRequest.getCaseNumbers())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "客户号不能为空");
        }
        if (CollectionUtils.isEmpty(personalPhoneRequest.getContactTypes())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "号码类型不能为空");
        }
        if (StringUtils.isBlank(personalPhoneRequest.getCampaignName())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "任务名称不能为空");
        }
        if (StringUtils.isBlank(personalPhoneRequest.getCircuitType())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "线路类型不能为空");
        }
        if(StringUtils.isBlank(personalPhoneRequest.getTelService())){
            personalPhoneRequest.setTelService(CallServiceType.HECC.getCode());
        }

        if(personalPhoneRequest.getDialImmediately()==null){
            personalPhoneRequest.setDialImmediately(Boolean.FALSE);
        }

        // 获取可拨打号码清单结果
        PlcMultiCallInfoResponse response = personalContactService.findPersonalPhone(personalPhoneRequest, userModel);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("status", "0");
        resultMap.put("message", "success");
        resultMap.put("data", response);
        return ResponseEntity.ok().body(resultMap);
    }

    /**
     * Find task phone status response entity.
     *
     * @param userModel the user model
     * @return the response entity
     */
    @ApiOperation(value = "根据任务id查询当前任务状态", notes = "根据任务id查询当前任务状态")
    @GetMapping(value = "/findTaskPhoneStatus")
    public ResponseEntity<Map<String, Object>> findTaskPhoneStatus(@ApiIgnore @CurrentOperator UserModel userModel) {

        PlcMultiCallInfoResponse response  = multiCallService.findTaskPhoneStatus(userModel);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("status", "0");
        resultMap.put("message", "success");
        resultMap.put("data", response);
        return ResponseEntity.ok().body(resultMap);
    }

    /**
     * Modify multi response entity.
     *
     * @param businessNo    the campaign id
     * @param operationType the operation type
     * @return the response entity
     */
    @ApiOperation(value = "开始、结束、暂停任务", notes = "开始、结束、暂停任务")
    @GetMapping(value = "/modifyMulti")
    public ResponseEntity<Map<String, Object>> modifyMulti(@RequestParam String businessNo,
                                                           @RequestParam String operationType,@ApiIgnore @CurrentOperator UserModel userModel
    ) {
        if (StringUtils.isBlank(businessNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "任务id不能为空");
        }
        if (StringUtils.isBlank(operationType)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "操作类型不能为空");
        }

        JSONObject obj = multiCallService.modifyMulti(businessNo, operationType,userModel);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("status", obj.getString("result"));
        resultMap.put("message", obj.getString("description"));
        return ResponseEntity.ok().body(resultMap);
    }

    /**
     * Update multi call status response entity.
     *
     * @param multiCallUpdateRequest the multi call update request
     * @return the response entity
     */
    @ApiOperation(value = "根据任务id,客户号，拨打电话更新状态", notes = "根据任务id,客户号，拨打电话更新状态")
    @PostMapping(value = "/updateMultiCallStatus")
    public ResponseEntity<Map<String, Object>> updateMultiCallStatus(@RequestBody MultiCallUpdateRequest multiCallUpdateRequest) {
        String caseNumber = multiCallUpdateRequest.getCaseNumber();
        if (StringUtils.isBlank(caseNumber)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "客户号不能为空");
        }
        String callNumber = multiCallUpdateRequest.getCallNumber();
        if (StringUtils.isBlank(callNumber)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "拨打的电话号码不能为空");
        }
        String batchRequestId = multiCallUpdateRequest.getBatchRequestId();
        if (StringUtils.isBlank(batchRequestId)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "任务id不能为空");
        }
        if (StringUtils.isBlank(multiCallUpdateRequest.getChannel())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "更新渠道不能为空");
        }
        if (StringUtils.isBlank(multiCallUpdateRequest.getCodeStatus())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "电话状态码不能为空");
        }
        String key = DistributedLockConstant.UPDATE_MULTI_CALL_STATUS_LOCK + batchRequestId + caseNumber + callNumber;
        boolean isLock = distributedLock.tryLock(key);
        if (isLock) {
            try {
                personalContactService.updateMultiCallStatus(multiCallUpdateRequest);
            } finally {
                distributedLock.unlock(key);
            }
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("status", "0");
        resultMap.put("message", "success");
        return ResponseEntity.ok().body(resultMap);
    }


    /**
     * Update multi call status response entity.
     *
     * @param ssgMultiCallUpdateRequest the multi call update request
     * @return the response entity
     */
    @ApiOperation(value = "根据任务id,客户号，拨打电话更新状态", notes = "根据任务id,客户号，拨打电话更新状态")
    @PostMapping(value = "/calls/ssg/callback")
    public ResponseEntity<Map<String, Object>> ssgMultiCallStatus(@RequestBody SsgMultiCallUpdateRequest ssgMultiCallUpdateRequest) {
        String callNumber = ssgMultiCallUpdateRequest.getCustomerNumber();
        if (StringUtils.isBlank(callNumber)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "拨打的电话号码不能为空");
        }
        String batchRequestId = ssgMultiCallUpdateRequest.getBatchRequestId();
        if (StringUtils.isBlank(batchRequestId)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "任务id不能为空");
        }        if (StringUtils.isBlank(ssgMultiCallUpdateRequest.getStatus())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "电话状态码不能为空");
        }
        String key = DistributedLockConstant.UPDATE_MULTI_CALL_STATUS_LOCK + batchRequestId + callNumber;
        boolean isLock = distributedLock.tryLock(key);
        if (isLock) {
            try {
                personalContactService.updateHeccMultiCallStatus(ssgMultiCallUpdateRequest);
            } finally {
                distributedLock.unlock(key);
            }
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("status", "0");
        resultMap.put("message", "success");
        return ResponseEntity.ok().body(resultMap);
    }





    /**
     * 一键多呼调用发送闪信
     *
     * @param req req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "一键多呼调用发送闪信", notes = "一键多呼调用发送闪信")
    @PostMapping("/multiCall/sendFlashLetter")
    public CommonResult<?> sendFlashLetterWhenMultiCall(@Valid @RequestBody MultiCallSendFlashLetterRequest req) {
        return multiCallService.sendFlashLetterWhenMultiCall(req);
    }

    /**
     * Query contact by uid and phone response entity.
     *
     * @param uid   the uid
     * @param phone the phone
     * @return the response entity
     */
    @ApiOperation(value = "根据任务id查询当前任务状态", notes = "根据任务id查询当前任务状态")
    @GetMapping(value = "/queryContactByUidAndPhone")
    public ResponseEntity<List<PersonalContactResponse>> queryContactByUidAndPhone(String uid, String phone) {
        if (StringUtils.isBlank(uid) || StringUtils.isBlank(phone)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "查询信息不能为空");
        }
        List<PersonalContactResponse> personalContacts = personalContactService.queryContactByUidAndPhone(uid, phone);
        return ResponseEntity.ok().body(personalContacts);
    }

    /**
     * Query phone type by role response entity.
     *
     * @param request the request
     * @return the response entity
     */
    @ApiOperation(value = "查询角色配置的号码类型", notes = "查询角色配置的号码类型")
    @PostMapping(value = "/phoneType/list/byRole")
    public ResponseEntity<List<PhoneTypeRoleResponse>> queryPhoneTypeByRole(@RequestBody @Validated QueryPhoneTypeByRoleRequest request) {
        List<PhoneTypeRoleResponse> result = contactService.queryPhoneTypeByRole(request.getRoleId());
        return ResponseEntity.ok().body(result);
    }

    /**
     * Update phone type by role response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    @ApiOperation(value = "修改角色配置的号码类型", notes = "修改角色配置的号码类型")
    @PostMapping(value = "phoneType/update/byRole")
    public ResponseEntity updatePhoneTypeByRole(@RequestBody @Validated UpdatePhoneTypeByRoleRequest request,@ApiIgnore @CurrentOperator UserModel userModel) {
        contactService.updatePhoneTypeByRole(request.getRoleId(), request.getParamCodeList(), userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * Update task status response entity.
     *
     * @param multiUpdateTaskStatus the multi update task status
     * @return the response entity
     */
    @ApiOperation(value = "根据任务id,客户号，拨打电话更新状态", notes = "根据任务id,客户号，拨打电话更新状态")
    @PostMapping(value = "/updateTaskStatus")
    public ResponseEntity<Map<String, Object>> updateTaskStatus(@RequestBody MultiUpdateTaskStatus multiUpdateTaskStatus) {
        String batchRequestId = multiUpdateTaskStatus.getBatchRequestId();
        if (StringUtils.isBlank(batchRequestId)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "任务编号不能为空");
        }

        PlcMultiCallTask plcMultiCallTask =plcMultiCallTaskRepository.findByCampaignId(batchRequestId);
        if(plcMultiCallTask!=null && MultiCallTaskStatusEnum.RUNNING.name().equals(plcMultiCallTask.getStatus())){
            plcMultiCallTaskRepository.updatePlcMultiCallTaskStatus(MultiCallTaskStatusEnum.PAUSED.name(),plcMultiCallTask.getBusinessNo());
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("status", "0");
        resultMap.put("message", "success");
        return ResponseEntity.ok().body(resultMap);
    }

    /**
     * 删除一键多呼任务
     *
     * @param campaignId the campaign id
     */
    @ApiOperation(value = "删除一键多呼任务", notes = "删除一键多呼任务")
    @GetMapping(value = "/ssgDelete")
    public void  ssgDelete(@RequestParam String campaignId) {

        multiCallService.ssgDeleteMultTask(campaignId);
    }

}
