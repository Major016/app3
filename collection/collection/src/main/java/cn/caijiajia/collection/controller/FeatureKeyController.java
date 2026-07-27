package cn.caijiajia.collection.controller;

import cn.caijiajia.callinfrastructure.feignclient.YxFeignClient;
import cn.caijiajia.collection.ares.domain.*;
import cn.caijiajia.collection.ares.mapper.*;
import cn.caijiajia.collection.bo.outsource.CustomerInfoBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.req.ReductionAmtReq;
import cn.caijiajia.collection.common.req.TNQOrderReq;
import cn.caijiajia.collection.common.req.ThemisCaseJudgeReq;
import cn.caijiajia.collection.common.resp.ThemisCaseJudgeResp;
import cn.caijiajia.collection.constant.ContactRelationEnum;
import cn.caijiajia.collection.domain.RealTimeOutsourcedCollectionRecords;
import cn.caijiajia.collection.dto.LoanInfoNewItemFeignV2Ext;
import cn.caijiajia.collection.dto.PlcPersonalContactResp;
import cn.caijiajia.collection.feign.CollectioncoreClient;
import cn.caijiajia.collection.form.req.SmsCountReq;
import cn.caijiajia.collection.form.resp.SmsCountResp;
import cn.caijiajia.collection.mapper.OutsourcedCollectionRecordsMapper;
import cn.caijiajia.collection.mapper.RealTimeOutsourcedCollectionRecordsMapper;
import cn.caijiajia.collection.service.FeatureKeyService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseLabelInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseLabelInfoResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.collectioncore.feignclient.InputItemFeignClient;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@RestController
@RequestMapping(value = "/feature/key")
@Api(description = "输入项查询")
public class FeatureKeyController {

    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
//    @Autowired
//    private SipRecordMapper sipRecordMapper;
    @Resource
    private RealTimeOutsourcedCollectionRecordsMapper realTimeRecordsMapper;
    @Resource
    private OutsourcedCollectionRecordsMapper outsourcedCollectionRecordsMapper;
    @Resource
    private PlcPersonalContactMapper plcPersonalContactMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Autowired
    private FeatureKeyService featureKeyService;
    @Autowired
    private CollectioncoreClient collectioncoreClient;
    @Autowired
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Autowired
    private YxFeignClient yxFeignClient;
    @Autowired
    private InputItemFeignClient inputItemFeignClient;

    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;
    @Resource
    private PlcCaseApplyRecordMapper plcCaseApplyRecordMapper;
//    @Resource
//    private SwitchConfigs switchConfigs;

    @ApiOperation(value = "AI实时转人工标签", notes = "AI实时转人工标签", httpMethod = "GET")
    @RequestMapping(value = "/getAiToManu", method = RequestMethod.GET)
    public String getAiToManu(@RequestParam("uid") String uid){
        try{
            String msg = plcCaseInfoMapper.getAiToManu(uid);
            if(StringUtils.isNotEmpty(msg)){
                return "Y";
            }
        }catch (Exception e){
            log.error("getAiToManu:{}",e);
        }

        return "N";
    }

    /**
     * 从AI系统获取信息并传递给手动处理的版本2接口。
     *
     * @param uid 用户唯一标识符，非必填参数。
     * @return 返回一个包含从AI系统获取的信息的字符串。
     */
    @ApiOperation(value = "AI实时转人工标签V2", notes = "AI实时转人工标签V2", httpMethod = "GET")
    @RequestMapping(value = "/getAiToManuV2", method = RequestMethod.GET)
    public String getAiToManuV2(@RequestParam(value = "uid",required = false) String uid){
        String msg="D#999";

        try{
            if(StringUtils.isBlank(uid)){
                return msg;
            }
            String caseNumber = plcCaseInfoMapper.getCaseNumber(uid);
            if(StringUtils.isBlank(caseNumber)){
                return "N";
            }
            int num = plcCaseInfoMapper.getAiToManuV2(caseNumber);
            if(num>0){
                return "Y";
            }else{
                return "N";
            }
        }catch (Exception e){
            log.error("getAiToManuV2:{}",e);
        }

        return msg;
    }

    /**
     * 联系人关系排序
     */
    private static final List<String> CONTACT_RELATION_SORTLIST = Arrays.asList(ContactRelationEnum.SELF_REGISTRATION_NUMBER.getCode(),
            ContactRelationEnum.URGENT_CONTACT.getCode(),
            ContactRelationEnum.GENERAL_CONTACT.getCode(),
            ContactRelationEnum.THE_THIRD_CONTACT.getCode(),
            ContactRelationEnum.THE_FOURTH_CONTACTS.getCode());

    @ApiOperation(value = "号码类型", notes = "号码类型", httpMethod = "GET")
    @RequestMapping(value = "/getCallPhoneType", method = RequestMethod.GET)
    public String getCallPhoneType(@RequestParam("uid") String uid,@RequestParam("contValue") String contValue){
        try{
            List<String> contactRelationList = plcCaseInfoMapper.getCallPhoneType(uid, contValue);
            if (!CollectionUtils.isEmpty(contactRelationList)) {
                contactRelationList.sort(Comparator.comparing(item -> CONTACT_RELATION_SORTLIST.contains(item) ? CONTACT_RELATION_SORTLIST.indexOf(item) : null,
                        Comparator.nullsLast(Comparator.naturalOrder())));
                return contactRelationList.get(0);
            }
        }catch (Exception e){
            log.error("getCallPhoneType:{}",e);
        }
        return "D#999";
    }


    @ApiOperation(value = "逾期阶段", notes = "逾期阶段", httpMethod = "GET")
    @RequestMapping(value = "/getParamName", method = RequestMethod.GET)
    public String getParamName(@RequestParam("callId") String callId){
        try{
            String msg = plcCaseInfoMapper.getParamName(callId);
            if(StringUtils.isNotEmpty(msg)){
                return msg;
            }
        }catch (Exception e){
            log.error("getCallPhoneType:{}",e);
        }
        return "无";
    }


    @ApiOperation(value = "是否打给本人", notes = "是否打给本人", httpMethod = "GET")
    @RequestMapping(value = "/getCallSelf", method = RequestMethod.GET)
    public String getCallSelf(@RequestParam("callId") String callId){
        try{
            String msg = plcCaseInfoMapper.getCallSelf(callId);
            if(StringUtils.isNotEmpty(msg)){
                return msg;
            }
        }catch (Exception e){
            log.error("getCallPhoneType:{}",e);
        }
        return "无";
    }


    @ApiOperation(value = "电话总结码", notes = "电话总结码", httpMethod = "GET")
    @RequestMapping(value = "/getPhoneCode", method = RequestMethod.GET)
    public String getPhoneCode(@RequestParam("callId") String callId){
        try{
            String msg = plcCaseInfoMapper.getPhoneCode(callId);
            if(StringUtils.isNotEmpty(msg)){
                return msg;
            }
        }catch (Exception e){
            log.error("getPhoneCode:{}",e);
        }
        return "无";
    }


    @ApiOperation(value = "常量配置", notes = "常量配置", httpMethod = "GET")
    @RequestMapping(value = "/getPlcConstantConfig", method = RequestMethod.GET)
    public List getPlcConstantConfig(@RequestParam("parentParamCode") String parentParamCode){
        try{
            List list = plcCaseInfoMapper.getPlcConstantConfig(parentParamCode);

            return list;
        }catch (Exception e){
            log.error("getPlcConstantCconfig:{}",e);
        }
        return new ArrayList();
    }


    @ApiOperation(value = "电话码释义", notes = "电话码释义", httpMethod = "GET")
    @RequestMapping(value = "/getPhoneCodeParaphrase", method = RequestMethod.GET)
    public String getPhoneCodeParaphrase(@RequestParam("callId") String callId){
        try{
            String msg = plcCaseInfoMapper.getPhoneCodeParaphrase(callId);
            if(StringUtils.isNotEmpty(msg)){
                return msg;
            }
        }catch (Exception e){
            log.error("getPlcConstantCconfig:{}",e);
        }
        return null;
    }


    @ApiOperation(value = "挂断方", notes = "挂断方", httpMethod = "GET")
    @RequestMapping(value = "/getReleaseCode", method = RequestMethod.GET)
    public String getReleaseCode(@RequestParam("callId") String callId){
        try{
            PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(callId);
            if (Objects.isNull(plcCallRecord)) {
                return "其他";
            }
            return featureKeyService.getReleaseCodeBySource(callId, plcCallRecord.getTelService());
//            if(StringUtils.isBlank(msg)){
//                return "其他";
//            }else if("1 Local".equals(msg)){
//                return "坐席挂机";
//            }else if("2 Remote".equals(msg)){
//                return "客户挂机";
//            }else{
//                return "其他";
//            }
        }catch (Exception e){
            log.error("getReleaseCode:{}",e);
        }
        return "其他";
    }


    @ApiOperation(value = "同步realtimeuid", notes = "同步realtimeuid", httpMethod = "GET")
    @RequestMapping(value = "/getRealTImeUid", method = RequestMethod.GET)
    public String getRealTImeUid(@RequestParam("callId") String callId){
        try{
            List<RealTimeOutsourcedCollectionRecords> list = realTimeRecordsMapper.selectNullUidById(Long.parseLong(callId));
            log.info("getRealTImeUid list:{}",list);
            list.stream().forEach(realTimeOutsourcedCollectionRecords -> {
                //根据客户号查uid
                List<String> custs = new ArrayList<>();
                custs.add(realTimeOutsourcedCollectionRecords.getCusNo());
                List<CustomerInfoBo> customerInfoBos = plcCaseInfoMapper.queryUidByCusNo(custs);
                log.info("customerInfoBos list:{}",customerInfoBos);

                if(CollectionUtil.isNotEmpty(customerInfoBos)&&StringUtils.isNotEmpty(customerInfoBos.get(0).getCustomerNo())){
                    log.info("customerInfoBos uid:{},id:{}",customerInfoBos.get(0).getUid(),realTimeOutsourcedCollectionRecords.getId());
                    realTimeRecordsMapper.updateUidById(customerInfoBos.get(0).getUid(),realTimeOutsourcedCollectionRecords.getId());
                }

            });
        }catch (Exception e){
            log.error("getReleaseCode:{}",e);
        }
        return "其他";
    }


    @ApiOperation(value = "是否承诺还款", notes = "是否承诺还款", httpMethod = "GET")
    @RequestMapping(value = "/getIsPromise", method = RequestMethod.GET)
    public String getIsPromise(@RequestParam("cusNo") String cusNo){
        String msg="D#999";
        try{
            int num = plcCaseInfoMapper.getIsPromise(cusNo);
            if(num>0){
                msg="1";
            }else{
                msg="0";
            }
        }catch (Exception e){
            log.error("getIsPromise:{}",e);
        }
        return msg;
    }

    @ApiOperation(value = "客户标签", notes = "客户标签", httpMethod = "GET")
    @RequestMapping(value = "/getCusLabel", method = RequestMethod.GET)
    public String getCusLabel(@RequestParam("uid") String uid){
        String msg="D#999";
        try{
            List<CustomerInfoBo> list = plcCaseInfoMapper.getCusLabel(uid);
            if(CollectionUtil.isEmpty(list)){
                return msg;
            }
            List<String> label = new ArrayList<>();
            list.stream().forEach(plcCaseInfo ->{
                label.add(plcCaseInfo.getUid());
            });
            return StrUtil.join(",",label);
        }catch (Exception e){
            log.error("getCusLabel:{}",e);
        }
        return msg;
    }


    @ApiOperation(value = "是否承诺还款uid", notes = "是否承诺还款uid", httpMethod = "GET")
    @RequestMapping(value = "/getIsPromiseByUid", method = RequestMethod.GET)
    public String getIsPromiseByUid(@RequestParam("uid") String uid){
        String msg="D#999";
        try{
            int num = plcCaseInfoMapper.getIsPromiseByUid(uid);
            if(num>0){
                msg="1";
            }else{
                msg="0";
            }
        }catch (Exception e){
            log.error("getIsPromise:{}",e);
        }
        return msg;
    }


    @ApiOperation(value = "昨日注册本人电话接通次数", notes = "昨日注册本人电话接通次数", httpMethod = "GET")
    @RequestMapping(value = "/getCallsSelfCntYd", method = RequestMethod.GET)
    public String getCallsSelfCntYd(@RequestParam("uid") String uid){
        String msg="D#999";
        try{
            String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(uid);
            if(StringUtils.isBlank(caseNumber)){
                return "0";
            }

            return plcCaseInfoMapper.getOutboundCallsSelfCntYd(caseNumber)+"";
        }catch (Exception e){
            log.error("getCallsSelfCntYd:{}",e);
        }
        return msg;
    }

    @ApiOperation(value = "今日注册本人电话接通次数", notes = "今日注册本人电话接通次数", httpMethod = "GET")
    @RequestMapping(value = "/getCallsSelfCntTd", method = RequestMethod.GET)
    public String getCallsSelfCntTd(@RequestParam("uid") String uid){
        String msg="D#999";
        try{
            String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(uid);
            if(StringUtils.isBlank(caseNumber)){
                return "0";
            }

            return plcCaseInfoMapper.getOutboundCallsSelfCntTd(caseNumber)+"";
        }catch (Exception e){
            log.error("getCallsSelfCntTd:{}",e);
        }
        return msg;
    }


    @ApiOperation(value = "昨日注册本人电话接通次数AI", notes = "昨日注册本人电话接通次数AI", httpMethod = "GET")
    @RequestMapping(value = "/getCallsSelfCntAIYd", method = RequestMethod.GET)
    public String getCallsSelfCntAIYd(@RequestParam("uid") String uid){
        String msg="D#999";
        try{
            return outsourcedCollectionRecordsMapper.getCallsSelfCntAIYd(uid)+"";
        }catch (Exception e){
            log.error("getCallsSelfCntAIYd:{}",e);
        }
        return msg;
    }

    @ApiOperation(value = "今日注册本人电话接通次数AI", notes = "今日注册本人电话接通次数AI", httpMethod = "GET")
    @RequestMapping(value = "/getCallsSelfCntAITd", method = RequestMethod.GET)
    public String getCallsSelfCntAITd(@RequestParam("uid") String uid){
        String msg="D#999";
        try{
            return outsourcedCollectionRecordsMapper.getCallsSelfCntAITd(uid)+"";
        }catch (Exception e){
            log.error("getCallsSelfCntAITd:{}",e);
        }
        return msg;
    }


    @ApiOperation(value = "昨日注册本人电话接通次数AC", notes = "昨日注册本人电话接通次数AC", httpMethod = "GET")
    @RequestMapping(value = "/getCallsSelfCntACYd", method = RequestMethod.GET)
    public String getCallsSelfCntACYd(@RequestParam("uid") String uid) {
        String msg = "D#999";
        try {
            return collectioncoreClient.getCallsSelfCntAcYd(uid);
        } catch (Exception e) {
            log.error("getCallsSelfCntACYd:{}", uid, e);
        }
        return msg;
    }

    @ApiOperation(value = "今日注册本人电话接通次数AC", notes = "今日注册本人电话接通次数AC", httpMethod = "GET")
    @RequestMapping(value = "/getCallsSelfCntACTd", method = RequestMethod.GET)
    public String getCallsSelfCntACTd(@RequestParam("uid") String uid) {
        String msg = "D#999";
        try {
            return collectioncoreClient.getCallsSelfCntAcTd(uid);
        } catch (Exception e) {
            log.error("getCallsSelfCntACTd:{}", uid, e);
        }
        return msg;
    }

    @ApiOperation(value = "呼叫类型", notes = "呼叫类型", httpMethod = "GET")
    @RequestMapping(value = "/getCallType", method = RequestMethod.GET)
    public String getCallType(@RequestParam(value = "callId",required = false) String callId){
        try{
            if(StringUtils.isEmpty(callId)){
                return "/";
            }
            String msg = plcCaseInfoMapper.getCallType(callId);
            if(StringUtils.isNotEmpty(msg)){
                return msg;
            }
        }catch (Exception e){
            log.error("getCallType:{}",e);
        }
        return "D#999";
    }

    @ApiOperation(value = "取每个客户对应的停催状态", notes = "取每个客户对应的停催状态", httpMethod = "GET")
    @RequestMapping(value = "/getStopCollectionStatus", method = RequestMethod.GET)
    public String getStopCollectionStatus(@RequestParam(value = "uid",required = true) String uid){
        try{
            PlcCaseInfo plcCaseInfo = plcCaseInfoMapper.selectSimpleByUid(uid);
            if (plcCaseInfo == null) {
                return String.valueOf(false);
            }
            String stopCollectionStatus = plcCaseInfo.getStopCollectionStatus();
            if(StringUtils.isNotEmpty(stopCollectionStatus)&& "YES".equals(stopCollectionStatus)){
                return true+"";
            }else {
                // 是否存在审批中的停催申请
                String caseNumber = plcCaseInfo.getCaseNumber();
                int count = plcCaseApplyRecordMapper.countPendingStopApplyByCaseNumber(caseNumber);
                return String.valueOf(count > 0);
            }
        }catch (Exception e){
            log.error("getStopCollectionStatus:{}",e);
            return "D#999";
        }
    }

    @ApiOperation(value = "取每个客户对应的号码", notes = "取每个客户对应的号码", httpMethod = "GET")
    @RequestMapping(value = "/getPersonalContactCount", method = RequestMethod.GET)
    public String getPersonalContactCount(@RequestParam(value = "uid",required = true) String uid,@RequestParam(value = "contValue",required = true) String contValue){
        try{
            String caseNumber = plcCaseInfoMapper.getCaseNumber(uid);
            if(ObjectUtil.isNotEmpty(caseNumber)){
                int count = plcCaseInfoMapper.getPersonalContactCount(caseNumber,contValue);
                if(count>0){
                    return true+"";
                }else {
                    return  false+"";
                }
            }else {
                return false+"";
            }
        }catch (Exception e){
            log.error("getPersonalContactCount:{}",e);
            return "D#999";
        }
    }





    @ApiOperation(value = "挂断方", notes = "挂断方", httpMethod = "GET")
    @RequestMapping(value = "/getCallReleaseCode", method = RequestMethod.GET)
    public String getCallReleaseCode(@RequestParam("uid") String uid){
        // 亿迅siprecord下线，接口废弃
//        try{
//            List<String> callIds = plcPersonalContactMapper.getCallIdByUid(uid);
//            if (!CollectionUtils.isEmpty(callIds)) {
//                return Objects.nonNull(callReleaseCode) && callReleaseCode == 0 ? "Y" : "N";
//            }
//            return "N";
//        }catch (Exception e){
//            log.error("getCallReleaseCode:{}",e);
//        }
        return "D#999";
    }


    @ApiOperation(value = "最大振铃时长", notes = "最大振铃时长", httpMethod = "GET")
    @RequestMapping(value = "/getCallMaxRingLength", method = RequestMethod.GET)
    public String getCallMaxRingLength(@RequestParam("uid") String uid) {
        try {
            String caseNumber = plcCaseInfoMapper.getCaseNumber(uid);
            if (StringUtils.isBlank(caseNumber)) {
                return "0";
            }
            String msg = plcCaseInfoMapper.getCallMaxRingLength(caseNumber);
            return StringUtils.isNotBlank(msg) ? msg : "0";
        } catch (Exception e) {
            log.error("getCallMaxRingLength:{}", e);
        }
        return "D#999";
    }


    @ApiOperation(value = "电话码", notes = "电话码", httpMethod = "GET")
    @RequestMapping(value = "/getCallPhoneCode", method = RequestMethod.GET)
    public String getCallPhoneCode(@RequestParam("uid") String uid){
        try{
            String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(uid);
            Integer count = plcPersonalContactMapper.getCallPhoneCode(caseNumber);
            return Objects.nonNull(count) && count == 0 ? "Y" : "N";
        }catch (Exception e){
            log.error("getCallPhoneCode:{}",e);
        }
        return "D#999";
    }

    @ApiOperation(value = "输入项查询委外到期日", notes = "输入项查询委外到期日", httpMethod = "GET")
    @RequestMapping(value = "/queryEntrustEndDate", method = RequestMethod.GET)
    public String queryEntrustEndDate(@RequestParam("uid") String uid){
        try{
            PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
            if (Objects.nonNull(caseInfo) && Objects.nonNull(caseInfo.getEntrustEndDate())) {
                return DateUtils.convert2Str(caseInfo.getEntrustEndDate(), DateUtils.YMDHMS2);
            }
        }catch (Exception e){
            log.error("queryEntrustEndDate:",e);
        }
        return "D#999";
    }


    @ApiOperation(value = "输入项查询客户留存到期日", notes = "输入项查询客户留存到期日", httpMethod = "GET")
    @RequestMapping(value = "/queryCaseExpireDate", method = RequestMethod.GET)
    public String queryCaseExpireDate(@RequestParam("uid") String uid){
        try{
            PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
            if (Objects.nonNull(caseInfo)) {
                Date caseExpireDate = plcCaseInfoMapper.getCaseInfoRecordByCaseNumber(caseInfo.getCaseNumber());
                if (Objects.nonNull(caseExpireDate)){
                    return DateUtils.convert2Str(caseExpireDate, DateUtils.YMDHMS2);
                }
            }
        }catch (Exception e){
            log.error("queryCaseExpireDate:",e);
        }
        return "D#999";
    }


    @ApiOperation(value = "外包商名称", notes = "外包商名称", httpMethod = "GET")
    @RequestMapping(value = "/getWbsName", method = RequestMethod.GET)
    public String getWbsName(@RequestParam(value="staffid",required = false) String staffid){
        String msg="D#999";
        try{
            if(StringUtils.isEmpty(staffid)){
                return "/";
            }
            String companyName = plcCaseInfoMapper.getWbsName(staffid);
            if(StringUtils.isNotEmpty(companyName)){
                return companyName;
            }
        }catch (Exception e){
            log.error("getWbsName",e);
        }
        return msg;
    }


    @ApiOperation(value = "内催经办职场", notes = "内催经办职场", httpMethod = "GET")
    @RequestMapping(value = "/getWorkPlace", method = RequestMethod.GET)
    public String getWorkPlace(@RequestParam(value = "staffid",required = false) String staffid){
        String msg="D#999";
        try{
            if(StringUtils.isEmpty(staffid)){
                return "/";
            }
            String workPlace = plcCaseInfoMapper.getWorkPlace(staffid);
            if(StringUtils.isNotEmpty(workPlace)){
                return workPlace;
            }
        }catch (Exception e){
            log.error("getWorkPlace",e);
        }
        return msg;
    }

    @ApiOperation(value = "发生时间", notes = "发生时间", httpMethod = "GET")
    @RequestMapping(value = "/getCaseTime", method = RequestMethod.GET)
    public String getCaseTime(@RequestParam(value = "callId",required = false) String callId){
        String msg="D#999";
        try{
            if(StringUtils.isEmpty(callId)){
                return "/";
            }
            Date caseTime = plcCaseInfoMapper.getCaseTime(callId);
            if(caseTime!=null){
                return DateUtils.convert2Str(caseTime,DateUtils.YMDHMS2);
            }
        }catch (Exception e){
            log.error("getCaseTime",e);
        }
        return msg;
    }


    @ApiOperation(value = "异常挂断", notes = "异常挂断", httpMethod = "GET")
    @RequestMapping(value = "/getCallAbnormalReleaseCode", method = RequestMethod.GET)
    public String getCallAbnormalReleaseCode(@RequestParam("uid") String uid){
        try {
            String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(uid);
            String code = plcCaseInfoMapper.getCallAbnormalReleaseCode(caseNumber);
            return StringUtils.isNotBlank(code) ? code : "N";
        }catch (Exception e){
            log.error("getCallAbnormalReleaseCode", e);
        }
        return "D#999";
    }

    @ApiOperation(value = "停空关", notes = "停空关", httpMethod = "GET")
    @RequestMapping(value = "/getCallStopOffLooCode", method = RequestMethod.GET)
    public String getCallStopOffLooCode(@RequestParam("uid") String uid){
        try {
            String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(uid);
            String code = plcCaseInfoMapper.getCallStopOffLooCode(caseNumber);
            return StringUtils.isNotBlank(code) ? code : "N";
        }catch (Exception e){
            log.error("getCallStopOffLooCode", e);
        }
        return "D#999";
    }


    @ApiOperation(value = "连续两次通时小于10秒", notes = "连续两次通时小于10秒", httpMethod = "GET")
    @RequestMapping(value = "/getCallTalklength2Limit10", method = RequestMethod.GET)
    public String getCallTalklength2Limit10(@RequestParam("uid") String uid){
        try {
            String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(uid);
            List<Integer> talkLengths = plcCaseInfoMapper.getCallTalklength2Limit10(caseNumber);
            if (!CollectionUtils.isEmpty(talkLengths) && talkLengths.size() > 1) {
                if (talkLengths.get(0) < 10 && talkLengths.get(1) < 10) {
                    return "Y";
                }
            }
            return "N";
        }catch (Exception e){
            log.error("getCallTalklength2Limit10", e);
        }
        return "D#999";
    }


    @ApiOperation(value = "根据坐席号来获取坐席辅助类型", notes = "根据坐席号来获取坐席辅助类型", httpMethod = "GET")
    @RequestMapping(value = "/getAssistTypeByAgentExt", method = RequestMethod.GET)
    public String getAssistTypeByAgentExt(@RequestParam("agentExt") String agentExt){
        try {
            //先查hecc
            String status = plcUserMapper.getAssistTypeByAgentExtByHecc(agentExt);
            if(StringUtils.isBlank(status)){
                status=plcUserMapper.getAssistTypeByAgentExt(agentExt);
            }
            return status;
        }catch (Exception e){
            log.error("getAssistTypeByAgentExt:{}",agentExt, e);
        }
        return null;
    }


    @ApiOperation(value = "机构负责人用户名", notes = "机构负责人用户名", httpMethod = "GET")
    @RequestMapping(value = "/getDeptOwnerUserName", method = RequestMethod.GET)
    public String getDeptOwnerUserName(@RequestParam(value = "staffid",required = false) String staffid){
        String msg="D#999";
        try{
            if(StringUtils.isEmpty(staffid)){
                return "/";
            }
            String deptOwnerUserName = plcCaseInfoMapper.getDeptOwnerUserName(staffid);
            if(StringUtils.isNotEmpty(deptOwnerUserName)){
                return deptOwnerUserName;
            }
        }catch (Exception e){
            log.error("getDeptOwnerUserName",e);
        }
        return msg;
    }

    @ApiOperation(value = "用户决策码", notes = "用户决策码", httpMethod = "GET")
    @RequestMapping(value = "/getStrategyCodeByUid", method = RequestMethod.GET)
    public String getStrategyCodeByUid(@RequestParam(value = "uid",required = true) String uid){
        String msg="D#999";
        try{
            if(StringUtils.isEmpty(uid)){
                return msg;
            }
            String strategyCode = plcCaseInfoMapper.getStrategyCodeByUid(uid);
            if(StringUtils.isNotEmpty(strategyCode)){
                return strategyCode;
            }else{
                return "N";
            }
        }catch (Exception e){
            log.error("getStrategyCodeByUid异常uid:{}",uid,e);
        }
        return msg;
    }
    @ApiOperation(value = "用户决策码V2", notes = "用户决策码V2", httpMethod = "GET")
    @RequestMapping(value = "/getStrategyCodeByUidV2", method = RequestMethod.GET)
    public Map<String,String> getStrategyCodeByUidV2(@RequestParam(value = "uid",required = true) String uid){
        Map<String,String> result = new HashMap<>();
        String msg="D#999";
        try{
            if(StringUtils.isEmpty(uid)){
                result.put("strategyCode",msg);
                return result;
            }
            String strategyCode = plcCaseInfoMapper.getStrategyCodeByUid(uid);
            if(StringUtils.isNotEmpty(strategyCode)){
                result.put("strategyCode",strategyCode);
                return result;
            }else{
                result.put("strategyCode","N");
                return result;
            }
        }catch (Exception e){
            log.error("getStrategyCodeByUid异常uid:{}",uid,e);
        }
        result.put("strategyCode",msg);
        return result;
    }

    @ApiOperation(value = "人员类型", notes = "人员类型", httpMethod = "GET")
    @RequestMapping(value = "/getUserType", method = RequestMethod.GET)
    public String getUserType(@RequestParam(value = "staffId",required = false) String staffId){
        try{
            if(StringUtils.isEmpty(staffId)){
                return "/";
            }
            String msg = plcCaseInfoMapper.getUserType(staffId);
            if(StringUtils.isNotEmpty(msg)){
                return msg;
            }
        }catch (Exception e){
            log.error("getCallType:{}",e);
        }
        return "D#999";
    }


    @ApiOperation(value = "前3天本人号码催收拨打详情接口", notes = "前3天本人号码催收拨打详情接口", httpMethod = "GET")
    @RequestMapping(value = "/getSelfCallRecordByDay", method = RequestMethod.GET)
    public List<Map<String,Object>> getSelfCallRecordByDay(String uid, Integer numDay){
       List<Map<String,Object>> records = new ArrayList<>();
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if(caseInfo==null){
            return records;
        }
        String caseNumber = caseInfo.getCaseNumber();
        return plcCaseInfoMapper.getSelfCallRecordByDay(caseNumber,numDay);
    }

    @ApiOperation(value = "取每个uid对应的三方当日拨打总次数", notes = "取每个uid对应的三方当日拨打总次数", httpMethod = "GET")
    @RequestMapping(value = "/getOtherCallNum", method = RequestMethod.GET)
    public String getOtherCallNum(@RequestParam(value = "uid",required = false) String uid){
        String msg="D#999";
        try{
            if(StringUtils.isEmpty(uid)){
                return "/";
            }

            PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
            if(caseInfo==null){
                return msg;
            }
            String caseNumber = caseInfo.getCaseNumber();
            return plcCaseInfoMapper.getOtherCallNum(caseNumber)+"";
        }catch (Exception e){
            log.error("getOtherCallNum",e);
        }
        return msg;
    }


    @ApiOperation(value = "查询经办所属的队列", notes = "查询经办所属的队列", httpMethod = "GET")
    @GetMapping("/getQueueNameByUserName")
    public String getQueueNameByUserName(@RequestParam(value = "staffId",required = false) String staffId){
        return featureKeyService.getQueueNameByUserName(staffId);
    }


    @ApiOperation(value = "当前小时的外呼量", notes = "当前小时的外呼量", httpMethod = "GET")
    @GetMapping("/getCurrentHoursCalls")
    public int getCurrentHoursCalls(@RequestParam(value = "uid",required = false) String uid){
        return plcCaseInfoMapper.getCurrentHoursCalls();
    }

    @ApiOperation(value = "根据uid和手机号查询号码关系", notes = "根据uid和手机号查询号码关系", httpMethod = "GET")
    @GetMapping("/getContactRelationByUidAndMobile")
    public String getContactRelationByUidAndMobile(@RequestParam(value = "uid",required = false) String uid,@RequestParam(value = "mobile",required = false) String mobile){
        try{
           if(StringUtils.isBlank(uid) || StringUtils.isBlank(mobile)){
               return "/";
           }
            String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(uid);
            List<String> contactRelationList = plcPersonalContactMapper.getContactRelationByUidAndMobile(caseNumber, mobile);
            if(CollectionUtils.isEmpty(contactRelationList)){
                return "D#999";
            }
            if(contactRelationList.size()>1){
                return "存在多个号码类型";
            }
            return contactRelationList.get(0);
        }catch (Exception e) {
            log.error("getContactRelationByUidAndMobile:{}", e);
        }
        return "D#999";
    }

    @ApiOperation(value = "根据uid查询当天接通次数", notes = "根据uid查询当天接通次数", httpMethod = "GET")
    @GetMapping("/queryConnectCountByUid")
    public Map<String,Long> queryConnectCountByUid(@RequestParam(value = "uid",required = false) String uid){
        return featureKeyService.queryConnectCountByUid(uid);
    }

    @ApiOperation(value = "根据uid查询当天接通次数", notes = "根据uid查询当天接通次数", httpMethod = "GET")
    @GetMapping("/getPhoneMaxCallDurationToday")
    public String getPhoneMaxCallDurationToday(@RequestParam(value = "contId",required = false) Long contId){

        try{
            if(contId==null){
                return "/";
            }
            Integer talkLength = plcCaseInfoMapper.getPhoneMaxCallDurationToday(contId);

            if(talkLength==null){
                return "N";
            }
            return talkLength.toString();
        }catch (Exception e) {
            log.error("getPhoneMaxCallDurationToday:{}", e);
        }
        return "D#999";
    }

    @ApiOperation(value = "根据uid获取用户当天有效接通次数", notes = "获取用户当天有效接通次数", httpMethod = "GET")
    @GetMapping("/getItemValueV2")
    public String getItemValueV2(@RequestParam(value = "uid",required = false) String uid){
        try{
            if(uid==null){
                return "/";
            }
            return featureKeyService.getItemValueV2(uid);
        }catch (Exception e) {
            log.error("getPhoneMaxCallDurationToday:{}", e);
        }
        return "D#999";
    }

    @ApiOperation(value = "当日工作手机发送量", notes = "当日工作手机发送量", httpMethod = "GET")
    @GetMapping("/getTodayWorkPhoneSendMsgCount")
    public String getTodayWorkPhoneSendMsgCount(@RequestParam(value = "userId", required = false) String userId) {
        try {
            Date start = DateUtils.getTimeAtStartOfDay(new Date());
            Date end = DateUtils.getTimeAtEndOfDay(new Date());
            return featureKeyService.getWorkPhoneSendMsgCount(userId, start, end);
        } catch (Exception e) {
            log.error("getTodayWorkPhoneSendMsgCount,userId:{}", userId, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "近一小时工作手机发送量", notes = "近一小时工作手机发送量", httpMethod = "GET")
    @GetMapping("/getLatestHourWorkPhoneSendMsgCount")
    public String getLatestHourWorkPhoneSendMsgCount(@RequestParam(value = "userId", required = false) String userId) {
        try {
            Date start = DateUtils.localDateTime2Date(LocalDateTime.now().minusHours(1));
            Date end = new Date();
            return featureKeyService.getWorkPhoneSendMsgCount(userId, start, end);
        } catch (Exception e) {
            log.error("getLatestHourWorkPhoneSendMsgCount,userId:{}", userId, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "近五分钟工作手机发送量", notes = "近五分钟工作手机发送量", httpMethod = "GET")
    @GetMapping("/getLatestMinuteWorkPhoneSendMsgCount")
    public String getLatestMinuteWorkPhoneSendMsgCount(@RequestParam(value = "userId", required = false) String userId) {
        try {
            Date start = DateUtils.localDateTime2Date(LocalDateTime.now().minusMinutes(5));
            Date end = new Date();
            return featureKeyService.getWorkPhoneSendMsgCount(userId, start, end);
        } catch (Exception e) {
            log.error("getLatestMinuteWorkPhoneSendMsgCount,userId:{}", userId, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "获取贷后短信发送统计", notes = "获取贷后短信发送统计")
    @PostMapping("/getSmsSendCount")
    public SmsCountResp getSmsSendCount(@Valid @RequestBody SmsCountReq req) {
        return featureKeyService.getSmsSendCount(req);
    }

    @ApiOperation(value = "停催结束时间距今时间差", notes = "停催结束时间距今时间差", httpMethod = "GET")
    @GetMapping("/getStopDifDay")
    public Integer getStopDifDay(@RequestParam(value = "uid") String uid,
                                @RequestParam(value = "phone") String phone){
        try{
            return featureKeyService.getStopDifDay(uid, phone);
        }catch (Exception e) {
            log.error("getStopDifDay error:", e);
            return null;
        }
    }

    @ApiOperation(value = "获取Uid分案时间", notes = "获取Uid分案时间", httpMethod = "GET")
    @GetMapping("/getCurrentDistributeTime")
    public String getCurrentDistributeTime(@RequestParam(value = "uid") String uid) {
        try {
            String time = featureKeyService.getCurrentDistributeTime(uid);
            if (StringUtils.isBlank(time)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            return time;
        } catch (Exception e) {
            log.error("error,uid:{}", uid, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "当日客户维度单个模版发送次数", notes = "客户维度单个模版发送次数", httpMethod = "GET")
    @GetMapping("/getTodayCustomerTemplateMsgSendCount")
    public String getTodayCustomerTemplateMsgSendCount(@RequestParam(value = "uid") String uid,
                                                       @RequestParam(value = "templateCode") String templateCode) {
        try {
            Date start = DateUtils.getTimeAtStartOfDay(new Date());
            Date end = DateUtils.getTimeAtEndOfDay(new Date());
            return featureKeyService.getMsgSendCount(uid, null, templateCode, start, end);
        } catch (Exception e) {
            log.error("getTodayCustomerTemplateMsgSendCount error,{}", e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "当日客户维度单个号码单个模版发送次数", notes = "客户维度单个号码单个模版发送次数", httpMethod = "GET")
    @GetMapping("/getTodayCustomerTemplatePhoneMsgSendCount")
    public String getTodayCustomerTemplatePhoneMsgSendCount(@RequestParam(value = "uid") String uid,
                                                            @RequestParam(value = "phone") String phone,
                                                            @RequestParam(value = "templateCode") String templateCode) {
        try {
            Date start = DateUtils.getTimeAtStartOfDay(new Date());
            Date end = DateUtils.getTimeAtEndOfDay(new Date());
            return featureKeyService.getMsgSendCount(uid, phone, templateCode, start, end);
        } catch (Exception e) {
            log.error("getTodayCustomerTemplatePhoneMsgSendCount error,{}", e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "获取老平台客户当日转人工拨号结果", notes = "获取老平台客户当日转人工拨号结果", httpMethod = "GET")
    @GetMapping("/getRealTimeOutsourcedCount")
    public String getRealTimeOutCountByUid(@RequestParam(value = "uid", required = false) String uid) {
        try {
            if (StringUtils.isBlank(uid)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            return String.valueOf(featureKeyService.getRealTimeOutCountByUid(uid));
        } catch (Exception e) {
            log.error("error,uid:{}", uid, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "获取老平台AI外呼次数（老平台）", notes = "获取老平台AI外呼次数（老平台）", httpMethod = "GET")
    @GetMapping("/getRealTimeOutCountByContactMobile")
    public String getRealTimeOutCountByContactMobile(@RequestParam(value = "contactMobile", required = false) String contactMobile) {
        try {
            if (StringUtils.isBlank(contactMobile)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            return String.valueOf(featureKeyService.getRealTimeOutCountByContactMobile(contactMobile));
        } catch (Exception e) {
            log.error("error,contactMobile:{}", contactMobile, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "客户当日转人工拨号结果", notes = "客户当日转人工拨号结果", httpMethod = "GET")
    @GetMapping(value = "/getToManualResult")
    public String getToManualResult(@RequestParam(value = "uid",required = false) String uid){
        String toManualResult="";
        if (StringUtils.isBlank(uid)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        try {
             toManualResult = collectioncoreClient.getToManualResult(uid);
        }catch (Exception e){
            toManualResult=CollectionConstants.DEFAULT_ERROR;
            log.error("error,uid:{}", uid, e);
        }
        return toManualResult;
    }

    @ApiOperation(value = "获取联系人ID", notes = "获取联系人ID", httpMethod = "GET")
    @GetMapping("/getContIdByServiceId")
    public Long getContIdByServiceId(@RequestParam(value = "caseNumber") String caseNumber,
                                @RequestParam(value = "phone") String phone){
        try{
            //根据serviceId去查
            PlcPersonalContactExample example = new PlcPersonalContactExample();
            example.createCriteria().andCaseNumberEqualTo(caseNumber).andContValueEqualTo(phone);
            List<PlcPersonalContact> phoneList = plcPersonalContactMapper.selectByExample(example);
            if (!CollectionUtils.isEmpty(phoneList)) {
                return phoneList.get(0).getId();
            }
            return null;
        }catch (Exception e) {
            log.error("getContIdByServiceId error:", e);
            return null;
        }
    }


    @ApiOperation(value = "获取客户状态", notes = "获取客户状态", httpMethod = "GET")
    @GetMapping("/getCaseInfoStatusByUid")
    public Map<String,String> getCaseInfoStatusByUid(@RequestParam(value = "uid") String uid){
        PlcCaseInfo plcCaseInfo =  plcCaseInfoMapper.getCaseInfoByUid(uid);
        Map<String,String> caseInfo = new HashMap<>();
        if(plcCaseInfo!=null){
            caseInfo.put("allocated_status",plcCaseInfo.getAllocatedStatus());
            caseInfo.put("stop_collection_status",plcCaseInfo.getStopCollectionStatus());
            caseInfo.put("collection_status",plcCaseInfo.getCollectionStatus());
        }
        return caseInfo;
    }

    @ApiOperation(value = "获取当日AI转人工案量", notes = "获取当日AI转人工案量", httpMethod = "GET")
    @GetMapping(value = "/getAiToManCnt")
    public String getAiToManCnt(){
        String toManualResult="";
        try {
            toManualResult = featureKeyService.getAiToManCntCache();
        }catch (Exception e){
            toManualResult=CollectionConstants.DEFAULT_ERROR;
            log.error("获取当日AI转人工案量error", e);
        }
        return toManualResult;
    }

    @ApiOperation(value = "获取Tob案件标签", notes = "获取Tob案件标签", httpMethod = "GET")
    @GetMapping("/getCaseTobLabel")
    public String getCaseTobLabel(CaseLabelInfoReq req) {
        try {
            if (StringUtils.isBlank(req.getUid())) {
                return StringUtils.EMPTY;
            }
            if (StringUtils.isBlank(req.getKey())) {
                return StringUtils.EMPTY;
            }
            if (StringUtils.isBlank(req.getTenantCode())) {
                return StringUtils.EMPTY;
            }
            CaseLabelInfoResp resp = collectionChannelFeignClient.getCaseLabel(req);
            if (null == resp) {
                return StringUtils.EMPTY;
            }
            return resp.getValue();
        } catch (Exception e) {
            log.error("error,req:{}", req, e);
        }
        return StringUtils.EMPTY;
    }


    @ApiOperation(value = "当日已发送的通知中心短信数量", notes = "当日已发送的通知中心短信数量", httpMethod = "GET")
    @GetMapping(value = "/getOriginalSendCount")
    public String getOriginalSendCount(@RequestParam("uid") String uid,
                                       @RequestParam("phone") String phone){
        String result="";
        try {
            result = featureKeyService.getOriginalSendCount(uid, phone);
        }catch (Exception e){
            result=CollectionConstants.DEFAULT_ERROR;
            log.error("获取当日已发送的通知中心短信数量error", e);
        }
        return result;
    }

    @ApiOperation(value = "当日已发送的工作手机短信数量", notes = "当日已发送的工作手机短信数量", httpMethod = "GET")
    @GetMapping(value = "/getAoChuangSendCount")
    public String getAoChuangSendCount(@RequestParam("uid") String uid,
                                       @RequestParam("phone") String phone){
        String result="";
        try {
            result = featureKeyService.getAoChuangSendCount(uid, phone);
        }catch (Exception e){
            result=CollectionConstants.DEFAULT_ERROR;
            log.error("获取当日已发送的工作手机短信数量error", e);
        }
        return result;
    }

    @ApiOperation(value = "挂断方", notes = "挂断方", httpMethod = "GET")
    @RequestMapping(value = "/getReleaseCodeBySource", method = RequestMethod.GET)
    public String getReleaseCodeBySource(@RequestParam(value = "callId", required = false) String callId,
                                         @RequestParam(value = "source", required = false) String source){
        if (StringUtils.isAnyBlank(callId, source)) {
            return "/";
        }
        try {
            return featureKeyService.getReleaseCodeBySource(callId, source);
        }catch (Exception e){
            log.error("获取录音挂断方异常,callId:{}，source:{}", callId , source, e);
            return CollectionConstants.DEFAULT_ERROR;
        }
    }

    @ApiOperation(value = "获取FeatureCube的事件Count", notes = "获取FeatureCube的事件Count", httpMethod = "GET")
    @GetMapping("/getFeatureCubeEventCount")
    public String getFeatureCubeEventCount(@RequestParam(value = "event", required = false) String event,
                                           @RequestParam(value = "key", required = false) String key,
                                           @RequestParam(value = "contactMobile", required = false) String contactMobile) {
        try {
            if (StringUtils.isBlank(event)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            if (StringUtils.isBlank(key)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            if (StringUtils.isBlank(contactMobile)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            return featureKeyService.getFeatureCubeEventCount(event, key, contactMobile);
        } catch (Exception e) {
            log.error("error,contactMobile:{}", contactMobile, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation("查询号码在预测外呼是未接通的次数")
    @GetMapping("/genesys/predict")
    public String predictPhoneCallCnt(@RequestParam(value = "phone", required = false) String phone) {
        return yxFeignClient.predictPhoneCallCnt(phone);
    }

    @ApiOperation("计算号码当天在AI新平台的外呼次数")
    @GetMapping("/aicallcnt")
    public String aiCallCnt(@RequestParam(value = "phone", required = false) String phone) {
        return inputItemFeignClient.aiCallCnt(phone);
    }

    @ApiOperation(value = "当日该客户该号码接通次数", notes = "当日该客户该号码接通次数", httpMethod = "GET")
    @RequestMapping(value = "/getThroughAmount", method = RequestMethod.GET)
    public String getThroughAmount(@RequestParam(value = "uid") String uid,
                                         @RequestParam(value = "phone") String phone){
        try {
            return featureKeyService.getThroughAmount(uid, phone);
        }catch (Exception e){
            log.error("获取当日该客户该号码接通次数异常,uid:{}，phone:{}", uid , phone, e);
            return CollectionConstants.DEFAULT_ERROR;
        }
    }

    @ApiOperation(value = "获取案件类型", notes = "获取案件类型", httpMethod = "GET")
    @RequestMapping(value = "/getNewFlag", method = RequestMethod.GET)
    public String getNewFlag(@RequestParam(value = "uid") String uid){
        try {
            return featureKeyService.getNewFlag(uid);
        }catch (Exception e){
            log.error("获取获取案件类型异常,uid:{}", uid, e);
            return CollectionConstants.DEFAULT_ERROR;
        }
    }

    @ApiOperation(value = "当日该客户该号码外呼总次数（ares+工作手机）", notes = "当日该客户该号码外呼总次数（ares+工作手机）", httpMethod = "GET")
    @RequestMapping(value = "/getOutBoundCount", method = RequestMethod.GET)
    public String getOutBoundCount(@RequestParam(value = "uid") String uid,
                                   @RequestParam(value = "phone") String phone){
        try {
            return featureKeyService.getOutBoundCount(uid, phone);
        }catch (Exception e){
            log.error("获取当日该客户该号码外呼总次数（ares+工作手机）异常,uid:{}", uid, e);
            return CollectionConstants.DEFAULT_ERROR;
        }
    }

    @ApiOperation(value = "当日已下电话码code及下码序号(按催记记录时间倒序排序)",
            notes = "当日已下电话码code及下码序号(按催记记录时间倒序排序)", httpMethod = "GET")
    @RequestMapping(value = "/getPhoneCodeList", method = RequestMethod.GET)
    public String getPhoneCodeList(@RequestParam(value = "uid") String uid,
                                   @RequestParam(value = "phone") String phone){
        try {
            return featureKeyService.getPhoneCodeList(uid, phone);
        }catch (Exception e){
            log.error("获取当日已下电话码code及下码序号(按催记记录时间倒序排序)异常,uid:{}", uid, e);
            return featureKeyService.errorResult();
        }
    }

    @ApiOperation(value = "近半月在系统新增本人号码的次数", notes = "近半月在系统新增本人号码的次数", httpMethod = "GET")
    @RequestMapping(value = "/countPersonalContactSelfRelation", method = RequestMethod.GET)
    public String countPersonalContactSelfRelation(@RequestParam(value = "uid", required = false) String uid) {
        try {
            if (StringUtils.isBlank(uid)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            return featureKeyService.countPersonalContactSelfRelation(uid);
        } catch (Exception e) {
            log.error("error,uid:{}", uid, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "uid是否首期逾期", notes = "uid是否首期逾期", httpMethod = "GET")
    @RequestMapping(value = "/firstInstallmentOverdue", method = RequestMethod.GET)
    public String firstInstallmentOverdue(@RequestParam(value = "uid", required = false) String uid,
                                          @RequestParam(value = "tenantCode", required = false) String tenantCode) {
        try {
            if (StringUtils.isBlank(uid)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            if (StringUtils.isBlank(tenantCode)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            return featureKeyService.firstInstallmentOverdue(uid, tenantCode);
        } catch (Exception e) {
            log.error("error,uid:{}", uid, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }


    @ApiOperation(value = "否有有效赋强公证业务", notes = "否有有效赋强公证业务", httpMethod = "GET")
    @RequestMapping(value = "/getNotaryApplySuccessToday", method = RequestMethod.GET)
    public String getNotaryApplySuccessToday(@RequestParam(value = "uid", required = false) String uid) {
        try {
            if (StringUtils.isBlank(uid)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(uid);
            if(StringUtils.isBlank(caseNumber)){
                return "0";
            }
            int num =plcCaseInfoMapper.getNotaryApplySuccessToday(caseNumber);

            if(num>0){
                return "1";
            }
            return "0";
        } catch (Exception e) {
            log.error("error,uid:{}", uid, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }


    @ApiOperation(value = "根据uuid来获取工作手机的话务信息", notes = "根据uuid来获取工作手机的话务信息", httpMethod = "GET")
    @RequestMapping(value = "/getWorkPhoneCallInfoByUuid", method = RequestMethod.GET)
    public Map<String,Object> getWorkPhoneInfoByUuid(@RequestParam(value = "callUuid", required = false) String callUuid) {
        Map<String,Object> map = new HashMap<>();
        try {
            if (StringUtils.isBlank(callUuid)) {
                return map;
            }
            PlcCallRecordExample plcCallRecordExample = new PlcCallRecordExample();
            plcCallRecordExample.createCriteria().andCallUuidEqualTo(callUuid);
            List<PlcCallRecord> list = plcCallRecordMapper.selectByExample(plcCallRecordExample);
            if(CollectionUtils.isEmpty(list)){
                return map;
            }
            PlcCallRecord plcCallRecord = list.get(0);
            map.put("contName",plcCallRecord.getContName());
            if(StringUtils.isBlank(plcCallRecord.getCaseNumber())){
                return map;
            }
            String uid = plcCaseInfoMapper.getCaseUid(plcCallRecord.getCaseNumber());
            map.put("uid",uid);
            return map;
        } catch (Exception e) {
            log.error("error,callUuid:{}", callUuid, e);
        }
        return map;
    }

    @ApiOperation(value = "否有有效赋强公证业务", notes = "否有有效赋强公证业务", httpMethod = "GET")
    @RequestMapping(value = "/getNotaryExecuteByUid", method = RequestMethod.GET)
    public String getNotaryExecuteByUid(@RequestParam(value = "uid", required = false) String uid) {
        try {
            if (StringUtils.isBlank(uid)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            String caseNumber = plcCaseInfoMapper.getCaseNumberByUid(uid);
            if(StringUtils.isBlank(caseNumber)){
                return "0";
            }
            int num =plcCaseInfoMapper.getNotaryExecuteByUid(caseNumber);

            if(num>0){
                return "1";
            }
            return "0";
        } catch (Exception e) {
            log.error("error,uid:{}", uid, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "该客户当前逾期订单的赋强公证状态", notes = "该客户当前逾期订单的赋强公证状态", httpMethod = "GET")
    @RequestMapping(value = "/getNotaryOverdueOrderExecuteNumByUid", method = RequestMethod.GET)
    public String getNotaryOverdueOrderExecuteNumByUid(@RequestParam(value = "uid", required = false) String uid) {
        try {
            if (StringUtils.isBlank(uid)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            return featureKeyService.getNotaryOverdueOrderExecuteNumByUid(uid);
        } catch (Exception e) {
            log.error("error,uid:{}", uid, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    @ApiOperation(value = "通过不同场景查询，该客户手工+AI当日接通/外呼总次数", notes = "通过不同场景查询，该客户手工+AI当日接通/外呼总次数", httpMethod = "GET")
    @GetMapping(value = "/getCountAiAndManualCallByScene")
    public String getCountAiAndManualCallByScene(@RequestParam(value = "uid", required = false) String uid,
                                                 @RequestParam(value = "caseNumber", required = false) String caseNumber,
                                                 @RequestParam(value = "scene", required = false) String scene) {
        try {
            if (StringUtils.isBlank(scene)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            return featureKeyService.countAiAndManualCallByScene(uid, caseNumber, scene);
        } catch (Exception e) {
            log.error("error,uid:{},caseNumber:{},scene:{}", uid, caseNumber, scene, e);
            return CollectionConstants.DEFAULT_ERROR;
        }
    }

    @ApiOperation(value = "获取线路前缀", notes = "获取线路前缀", httpMethod = "GET")
    @GetMapping(value = "/getPhoneCircuitPrefix")
    public String getPhoneCircuitPrefix(@RequestParam(value = "callId", required = false) String callId) {
        try {
            if (StringUtils.isBlank(callId)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            return featureKeyService.getPhoneCircuitPrefix(callId);
        } catch (Exception e) {
            log.error("error,callId:{}", callId, e);
            return CollectionConstants.DEFAULT_ERROR;
        }
    }

    @ApiOperation(value = "获取loanCore订单信息并添加二级渠道", notes = "获取loanCore订单信息并添加二级渠道", httpMethod = "POST")
    @PostMapping(value = "/getLoanCoreDataWithChannelLv2Name")
    public List<LoanInfoNewItemFeignV2Ext> getLoanCoreDataWithChannelLv2Name(@RequestBody TNQBillReqFeign billReq){
       return featureKeyService.getLoanCoreDataWithChannelLv2Name(billReq);
    }

    @ApiOperation(value = "获取最近backdays天内行动码", notes = "获取最近backdays天内行动码", httpMethod = "GET")
    @GetMapping(value = "/getCaseActionCodesLatestDays")
    public List<String> getCaseActionCodes(@RequestParam(value = "customerNo", required = false) String customerNo,
                                           @RequestParam(value = "latestDays", required = false,defaultValue = "2") Integer latestDays){
        return featureKeyService.getCaseActionCodes(customerNo, latestDays);
    }

    @ApiOperation(value = "获取联系人信息", notes = "获取联系人信息", httpMethod = "GET")
    @GetMapping(value = "/getPersonalContact")
    public List<PlcPersonalContactResp> getPersonalContact(@RequestParam(value = "uid", required = false) String uid){
        return featureKeyService.getPersonalContact(uid);
    }

    @ApiOperation(value = "客户名下在催订单交易流水信息查询", notes = "客户名下在催订单交易流水信息查询", httpMethod = "POST")
    @PostMapping(value = "/getCollectionTnqOrder")
    public List<LoanOrderItemFeign> getCollectionTnqOrder(@RequestBody TNQOrderReq tnqOrderReq) {
        return featureKeyService.getCollectionTnqOrder(tnqOrderReq);
    }

    @ApiOperation(value = "当日队列和职场已使用普通/特殊减免额度", notes = "当日队列和职场已使用普通/特殊减免额度")
    @PostMapping(value = "/getReductionAmt")
    public String getReductionAmt(@Valid @RequestBody ReductionAmtReq req) {
        try {
            return featureKeyService.getReductionAmt(req);
        } catch (Exception e) {
            log.error("error,req:{}", req, e);
            return CollectionConstants.DEFAULT_ERROR;
        }
    }

    /**
     * 是否themis系统案件
     *
     * @param req req
     * @return ThemisCaseJudgeResp
     */
    @ApiOperation(value = "是否themis系统案件", notes = "是否themis系统案件")
    @PostMapping("/themis/case/judge")
    public ThemisCaseJudgeResp isThemisCase(@Valid @RequestBody ThemisCaseJudgeReq req) {
        return featureKeyService.isThemisCase(req);
    }

    /**
     * 统计当日工作手机发送的短信计费
     *
     * @param devicePhone SIM卡号
     * @return String
     */
    @ApiOperation("统计当日工作手机发送的短信计费")
    @GetMapping("/workphone/sms/today/count")
    public String getWorkPhoneSmsTodayCount(@RequestParam(value = "devicePhone") String devicePhone) {
        try {
            return featureKeyService.getWorkPhoneSmsTodayCount(devicePhone);
        } catch (Exception e) {
            log.error("error,devicePhone:{}", devicePhone, e);
            return CollectionConstants.DEFAULT_ERROR;
        }
    }
}