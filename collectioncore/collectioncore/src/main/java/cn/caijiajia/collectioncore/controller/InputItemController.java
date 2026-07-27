package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.InputItemRequest;
import cn.caijiajia.collectioncore.common.req.InputRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallCountResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.service.aicall.AiCallRecordService;
import cn.caijiajia.collectioncore.service.input.InputService;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/11/12 17:54
 */
@RestController
@Slf4j
@Api(tags = "智催输入项")
public class InputItemController {

    @Autowired
    private AiCallRecordService aiCallRecordService;

    @Autowired
    private InputService inputService;

    /**
     * 通过 uid 获取输入项
     *
     * @param inputItemRequest 输入项目请求
     * @return map<string 、 long>
     */
    @PostMapping(value = "/getItemValue")
    public Map<String,Long> getImputItemByUid(@RequestBody InputItemRequest inputItemRequest){
        return aiCallRecordService.getImputItemByUid(inputItemRequest.getUid());
    }

    /**
     * 通过 uid 获取参数名称
     *
     * @param inputRequest 输入请求
     * @return 字符串
     */
    @PostMapping(value = "/getParamName")
    public String getParamNameByUid(@RequestBody@Validated InputRequest inputRequest){
        return inputService.getParamNameByUid(inputRequest);
    }

    /**
     * 获取电话类型
     *
     * @param inputRequest 输入请求
     * @return 字符串
     */
    @PostMapping(value = "/getPhoneType")
    public String getPhoneType(@RequestBody@Validated InputRequest inputRequest){
        return inputService.getPhoneType(inputRequest);
    }

    /**
     * 获取电话代码
     * @param inputRequest 输入请求
     * @return 字符串
     */
    @PostMapping(value = "/getPhoneCode")
    public String getPhoneCode(@RequestBody@Validated InputRequest inputRequest){
        return inputService.getPhoneCode(inputRequest);
    }

    /**
     * 查询 uid 为 complain
     *
     * @param inputRequest 输入请求
     * @return 整数
     */
    @PostMapping(value = "/queryUidIsComplain")
    public Integer queryUidIsComplain(@RequestBody@Validated InputItemRequest inputRequest){
        return inputService.queryUidIsComplain(inputRequest);
    }

    /**
     * 按数据 ID 查询会话
     *
     * @param qualityDataId 质量数据 ID
     * @return 字符串
     */
    @GetMapping("/querySessionByDataId")
    public String querySessionByDataId(@RequestParam(required = false) String qualityDataId){
        return inputService.querySessionByDataId(qualityDataId);
    }

    /**
     * 查询质量从 ID 开始
     *
     * @param qualityResultInfoId 质量结果信息 ID
     * @return 字符串
     */
    @GetMapping("/queryQualityStartById")
    @ApiOperation(value = "会话开始时间", notes = "会话开始时间", httpMethod = "GET")
    public String queryQualityStartById(@RequestParam(value = "qualityResultInfoId",required = false) String qualityResultInfoId){
        return inputService.queryQualityStartById(qualityResultInfoId);
    }

    /**
     * 按 UID 查询连接计数
     *
     * @param uid uid
     * @return map<string 、 long>
     */
    @GetMapping(value = "/queryConnectCountByUid")
    public Map<String,Long> queryConnectCountByUid(@RequestParam(value = "uid",required = false) String uid){
        return aiCallRecordService.queryConnectCountByUid(uid);
    }

    /**
     * 获取项目值 v2
     *
     * @param uid uid
     * @return 字符串
     */
    @GetMapping(value = "/getItemValueV2")
    public String getItemValueV2(@RequestParam(value = "uid",required = false) String uid){
        return aiCallRecordService.getItemValueV2(uid);
    }

    /**
     * 接听电话 自己 CNT 交流 码
     *
     * @param uid uid
     * @return 字符串
     */
    @ApiOperation(value = "昨日注册本人电话接通次数AC", notes = "昨日注册本人电话接通次数AC", httpMethod = "GET")
    @GetMapping(value = "/getCallsSelfCntAcYd")
    public String getCallsSelfCntAcYd(@RequestParam("uid") String uid) {
        return inputService.getCallsSelfCntAcYd(uid);
    }

    /**
     * 接电话 SELF CNT AC TD
     *
     * @param uid uid
     * @return 字符串
     */
    @ApiOperation(value = "今日注册本人电话接通次数AC", notes = "今日注册本人电话接通次数AC", httpMethod = "GET")
    @GetMapping(value = "/getCallsSelfCntAcTd")
    public String getCallsSelfCntAcTd(@RequestParam("uid") String uid) {
        return inputService.getCallsSelfCntAcTd(uid);
    }

    /**
     * 获取手动结果
     *
     * @param uid uid
     * @return 字符串
     */
    @ApiOperation(value = "客户当日转人工拨号结果", notes = "客户当日转人工拨号结果", httpMethod = "GET")
    @GetMapping(value = "/getToManualResult")
    public String getToManualResult(@RequestParam(value = "uid",required = false) String uid){
       return inputService.getToManualResult(uid);
    }


    /**
     * 获取电话 CNT
     *
     * @param phone 电话
     * @return map<string 、 long>
     */
    @GetMapping(value = "/getPhoneCallCnt")
    public Map<String,Long> getPhoneCallCnt(@RequestParam(value = "phone",required = false) String phone){
        return aiCallRecordService.getPhoneCallCnt(phone);
    }

    /**
     * 获取总呼叫 CNT
     *
     * @return 地图
     */
    @GetMapping(value = "/getTotalCallCnt")
    public Map getTotalCallCnt(){
        return aiCallRecordService.getAiCallCircuitPrefixCnt();
    }

    /**
     * 获取手机是自身
     *
     * @param uid   uid
     * @param phone 电话
     * @return 布尔
     */
    @GetMapping(value = "/getPhoneIsSelf")
    public Boolean getPhoneIsSelf(@RequestParam(value = "uid",required = false) String uid,@RequestParam(value = "phone",required = false) String phone){
        log.info("getPhoneIsSelf,uid:{},phone:{}",uid,phone);
        if (StringUtils.isAnyBlank(uid,phone)){
            return null;
        }
        return inputService.getPhoneIsSelf(uid,phone);
    }


    /**
     * AI 呼叫 CNT
     *
     * @param phone 电话
     * @return 字符串
     */
    @ApiOperation(value = "计算号码当天在AI新平台的外呼次数", notes = "计算号码当天在AI新平台的外呼次数", httpMethod = "GET")
    @GetMapping(value = "/aicallcnt/{phone}")
    public String aiCallCnt(@PathVariable String phone){
       return inputService.aiCallCnt(phone);
    }


    /**
     * 获取 AI 调用计数
     *
     * @param uid                uid
     * @param outboundObjectType 出站对象类型
     * @return AI 调用计数 Resp
     */
    @ApiOperation(value = "当日AI外呼次数查询接口", notes = "当日AI外呼次数查询接口", httpMethod = "GET")
    @GetMapping(value = "/getAiCallCount")
    public AiCallCountResp getAiCallCount(@RequestParam(value = "uid") String uid, @RequestParam(value = "outboundObjectType") String outboundObjectType){
        log.info("getAiCallCount,uid:{},outboundObjectType:{}",uid,outboundObjectType);
        return aiCallRecordService.getAiCallCount(uid,outboundObjectType);
    }

    /**
     * 通过 uid 查询 AI 调用记录
     *
     * @param uid uid
     * @return 结果 DTO
     */
    @ApiOperation(value = "当日AI结果", notes = "当日AI结果", httpMethod = "GET")
    @GetMapping(value = "/queryAiCallRecordByUid")
    public ResultDto queryAiCallRecordByUid(@RequestParam(value = "uid",required = false) String uid) {
        ResultDto resultDto = new ResultDto();
        if (StringUtils.isEmpty(uid)) {
            log.warn("当日AI结果uid为空");
            resultDto.setData(Lists.newArrayList());
            return resultDto;
        }
        resultDto.setData(aiCallRecordService.queryAiCallRecordByUid(uid));
        return resultDto;
    }


    /**
     * 交互式短信当日发送次数
     *
     * @param uid   uid
     * @param phone 手机号
     * @return 交互式短信发送次数
     */
    @ApiOperation(value = "交互式短信发送次数", notes = "交互式短信发送次数", httpMethod = "GET")
    @GetMapping(value = "/queryAiSmsSendCount")
    public Map<String,Long> queryAiSmsSendCount(@RequestParam(value = "uid") String uid,@RequestParam(value = "phone") String phone) {
        return inputService.queryAiSmsSendCount(uid,phone);
    }

}
