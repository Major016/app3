package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.ares.domain.PlcUserAgentRecord;
import cn.caijiajia.collection.bo.MultiCallResponse;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.req.MedDealingCaseReq;
import cn.caijiajia.collection.service.FeatureKeyService;
import cn.caijiajia.collection.service.FeatureNewService;
import cn.caijiajia.collection.service.WorkPhoneService;
import cn.caijiajia.coupon.common.support.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * The type Feature new controller.
 */
@Slf4j
@RestController
@RequestMapping(value = "/feature/new")
@Api(description = "新输入项查询")
public class FeatureNewController {

    @Autowired
    private FeatureNewService featureNewService;

    @Autowired
    private WorkPhoneService workPhoneService;

    @Autowired
    private FeatureKeyService featureKeyService;

    /**
     * 根据uid获取坐席记录
     *
     * @param uid the uid
     * @return user agent record by uid
     */
    @ApiOperation(value = "根据uid获取坐席记录", notes = "根据uid获取坐席记录", httpMethod = "GET")
    @RequestMapping(value = "/getUserAgentRecordByUid", method = RequestMethod.GET)
    public ResponseResult<PlcUserAgentRecord> getUserAgentRecordByUid(@RequestParam("uid") String uid) {

        ResponseResult<PlcUserAgentRecord> responseResult= new ResponseResult<>();
        PlcUserAgentRecord plcUserAgentRecord= featureNewService.getUserAgentRecordByUid(uid);
        responseResult.setResult(plcUserAgentRecord);
        return responseResult;
    }


    /**
     * 根据uid和手机号获一键多呼任务信息
     *
     * @param uid   the uid
     * @param phone the phone
     * @return multi call by uid and phone
     */
    @ApiOperation(value = "根据uid和手机号获一键多呼任务信息", notes = "根据uid获取坐席记录", httpMethod = "GET")
    @RequestMapping(value = "/getMultiCallByUidAndPhone", method = RequestMethod.GET)
    public ResponseResult<MultiCallResponse> getMultiCallByUidAndPhone(@RequestParam("uid") String uid, @RequestParam("phone") String phone) {

        ResponseResult<MultiCallResponse> responseResult= new ResponseResult<>();
        responseResult.setResult(featureNewService.getMultiCallByUidAndPhone(uid,phone));
        return responseResult;
    }

    /**
     * 根据手机号查短信封卡
     *
     * @param phone 手机号
     * @return work phone sms suspend status
     */
    @ApiOperation(value = "根据手机号查短信封卡", notes = "根据手机号查短信封卡", httpMethod = "GET")
    @RequestMapping(value = "/getWorkPhoneSmsSuspendStatus", method = RequestMethod.GET)
    public ResponseResult<Map<String,String>> getWorkPhoneSmsSuspendStatus( @RequestParam("phone") String phone) {

        ResponseResult<Map<String,String>> responseResult= new ResponseResult<>();
        Map<String,String> map = new HashMap<>();
        map.put("simStatus",workPhoneService.getWorkPhoneSmsSuspendStatus(phone));
        responseResult.setResult(map);
        return responseResult;
    }

    /**
     * 根据手机号查话务封卡
     *
     * @param phone 手机号
     * @return work phone call suspend status
     */
    @ApiOperation(value = "根据手机号查话务封卡", notes = "根据手机号查话务封卡", httpMethod = "GET")
    @RequestMapping(value = "/getWorkPhoneCallSuspendStatus", method = RequestMethod.GET)
    public ResponseResult<Map<String,String>> getWorkPhoneCallSuspendStatus( @RequestParam("phone") String phone) {

        ResponseResult<Map<String,String>> responseResult= new ResponseResult<>();
        Map<String,String> map = new HashMap<>();
        map.put("simStatus",workPhoneService.getWorkPhoneCallSuspendStatus(phone));
        responseResult.setResult(map);
        return responseResult;
    }



    /**
     * 根据云手机号查云手机短信封卡
     *
     * @param phone 手机号
     * @return cloud mobile sms suspend status
     */
    @ApiOperation(value = "根据云手机号查云手机短信封卡", notes = "根据云手机号查云手机短信封卡", httpMethod = "GET")
    @RequestMapping(value = "/getCloudMobileSmsSuspendStatus", method = RequestMethod.GET)
    public ResponseResult<Map<String,String>> getCloudMobileSmsSuspendStatus( @RequestParam("phone") String phone) {

        ResponseResult<Map<String,String>> responseResult= new ResponseResult<>();
        Map<String,String> map = new HashMap<>();
        map.put("simStatus",workPhoneService.getCloudMobileSmsSuspendStatus(phone));
        responseResult.setResult(map);
        return responseResult;
    }

    /**
     * 根据云手机号查云手机话务封卡
     *
     * @param phone 云手机号
     * @return cloud mobile call suspend status
     */
    @ApiOperation(value = "根据云手机号查云手机话务封卡", notes = "根据云手机号查云手机话务封卡", httpMethod = "GET")
    @RequestMapping(value = "/getCloudMobileCallSuspendStatus", method = RequestMethod.GET)
    public ResponseResult<Map<String,String>> getCloudMobileCallSuspendStatus( @RequestParam("phone") String phone) {
        ResponseResult<Map<String,String>> responseResult= new ResponseResult<>();
        Map<String,String> map = new HashMap<>();
        map.put("simStatus",workPhoneService.getCloudMobileCallSuspendStatus(phone));
        responseResult.setResult(map);
        return responseResult;
    }



    /**
     * 查询调解中的案件标识
     *
     * @param req req
     * @return String med dealing case flag
     */
    @ApiOperation(value = "查询调解中的案件标识", notes = "查询调解中的案件标识")
    @PostMapping("/getMedDealingCaseFlag")
    public String getMedDealingCaseFlag(@RequestBody MedDealingCaseReq req) {
        try {
            return featureNewService.getMedDealingCaseFlag(req);
        } catch (Exception e) {
            log.error("getMedDealingCaseFlag error,req:{}", req, e);
            return CollectionConstants.DEFAULT_ERROR;
        }
    }

    /**
     * 根据手机号查话务封卡
     *
     * @param uid uid
     * @return mediate by uid
     */
    @ApiOperation(value = "根据uid查调解信息", notes = "根据uid查调解信息", httpMethod = "GET")
    @RequestMapping(value = "/getMediateByUid", method = RequestMethod.GET)
    public Map<String,Object> getMediateByUid( @RequestParam("uid") String uid) {

        return featureNewService.getMedFeature(uid);
    }

    /**
     * 根据uid查调解结案透传信息
     *
     * @param uid uid
     * @return Map<String, Object>
     */
    @ApiOperation(value = "根据uid查调解结案透传信息", notes = "根据uid查调解结案透传信息", httpMethod = "GET")
    @RequestMapping(value = "/getMediateResolveInputByUid", method = RequestMethod.GET)
    public Map<String, Object> getMediateResolveInputByUid(@RequestParam("uid") String uid) {
        return featureNewService.getMediateResolveInputByUid(uid);
    }

    /**
     * 根据uid和手机号获取云短信发送次数
     *
     * @param uid   the uid
     * @param phone the phone
     * @return cloud sms send count
     */
    @ApiOperation(value = "根据uid和手机号获取云短信发送次数", notes = "根据uid和手机号获取云短信发送次数", httpMethod = "GET")
    @RequestMapping(value = "/getCloudSmsSendCount", method = RequestMethod.GET)
    public ResponseResult<String> getCloudSmsSendCount(@RequestParam("uid") String uid, @RequestParam("phone") String phone) {
        ResponseResult<String> responseResult= new ResponseResult<>();
        responseResult.setResult(featureKeyService.getCloudSmsSendCount(uid,phone));
        return responseResult;
    }


    /**
     * 根据uid查调解结案透传信息
     *
     * @param agentExt agentExt
     * @return Map<String, Object>
     */
    @ApiOperation(value = "根据分机号查询坐席信息", notes = "根据分机号查询坐席信息", httpMethod = "GET")
    @RequestMapping(value = "/getHeccInfoByAgentExt", method = RequestMethod.GET)
    public Map<String, Object> getHeccInfoByAgentExt(@RequestParam("agentExt") String agentExt) {
        return featureNewService.getHeccInfoByAgentExt(agentExt);
    }

}
