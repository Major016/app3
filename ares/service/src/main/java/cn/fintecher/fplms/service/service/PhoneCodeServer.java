package cn.fintecher.fplms.service.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.PhoneCode;
import cn.fintecher.fplms.entity.managentment.QPhoneCode;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.model.PhoneCodeModel;
import cn.fintecher.fplms.service.model.request.PhoneCodeRequest;
import cn.fintecher.fplms.service.model.response.PhoneCodeListResponse;
import cn.fintecher.fplms.service.model.response.PhoneCodesResponse;
import cn.fintecher.fplms.service.model.result.ResEntity;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.reflect.TypeToken;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PhoneCodeServer {

    @Autowired
    private PhoneCodeRepository phoneCodeRepository;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;

    @Autowired
    private Configs configs;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CaseInfoRecordExtRepository caseInfoRecordExtRepository;

    @Autowired
    private RecordExtendPendingRepository recordExtendPendingRepository;

    public List<PhoneCodesResponse> phoneCodesList(List<String> phoneCodes) {
        Iterable<PhoneCode> PhoneCodes = phoneCodeRepository.findAll(QPhoneCode.phoneCode.enabledStatus.eq(CommonState.ENABLED).
                and(QPhoneCode.phoneCode.telephoneCode.in(phoneCodes)));
        List<PhoneCode> phoneCodesList = IterableUtils.toList(PhoneCodes);
        List<PhoneCodesResponse> collect = phoneCodesList.stream().map(v -> {
            PhoneCodesResponse phoneCodesResponse = new PhoneCodesResponse();
            phoneCodesResponse.setPhoneCode(v.getTelephoneCode());
            phoneCodesResponse.setPhoneCodeParaphrase(v.getPhoneCodeParaphrase());
            return phoneCodesResponse;
        }).collect(Collectors.toList());
        return collect;
    }

    /**
     * 直接设置extend信息
     * @param caseNumber
     * @param phoneCode
     * @param checkAt
     * @param caseInfoRecordId
     */
    public void saveCaseInfoExtend(String caseNumber, String phoneCode, Date checkAt, Long caseInfoRecordId){
        String lockKey = getUpdatePhoneCodeRedisKey(caseNumber);
        distributedLock.lock(lockKey);
        try{
            if (caseInfoRecordId != null) {
                PlcCaseInfoRecordExt caseInfoRecordExtend = caseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc(caseNumber);
                //不存在 新增
                if(caseInfoRecordExtend == null){
                    caseInfoRecordExtend = new PlcCaseInfoRecordExt();
                    caseInfoRecordExtend.setCaseInfoRecordId(caseInfoRecordId);
                    caseInfoRecordExtend.setCaseNumber(caseNumber);
                    caseInfoRecordExtend.setPtpCode(phoneCode);
                    caseInfoRecordExtend.setPtpUpdateAt(checkAt);
                }else {
                    //存在 recordId一致 更新
                    if(Objects.equals(caseInfoRecordExtend.getCaseInfoRecordId(), caseInfoRecordId)){
                        if (caseInfoRecordExtend.getPtpUpdateAt() == null ||
                                checkAt.after(caseInfoRecordExtend.getPtpUpdateAt())) {
                            caseInfoRecordExtend.setPtpCode(phoneCode);
                            caseInfoRecordExtend.setPtpUpdateAt(checkAt);
                        }else{
                            return;
                        }
                    }else {
                        //存在 recordId不一致
                        Date now = new Date();
                        caseInfoRecordExtend.setCaseInfoRecordId(caseInfoRecordId);
                        caseInfoRecordExtend.setCaseNumber(caseNumber);
                        caseInfoRecordExtend.setPtpCode(phoneCode);
                        caseInfoRecordExtend.setPtpUpdateAt(checkAt);
                        caseInfoRecordExtend.setCaseRemark(null);
                        caseInfoRecordExtend.setCreatedAt(now);
                        caseInfoRecordExtend.setUpdatedAt(now);
                    }
                }
                log.info("caseInfoRecordExtend:{}", caseInfoRecordExtend);
                caseInfoRecordExtRepository.save(caseInfoRecordExtend);
            }else {
                //插入pending表
                PlcRecordExtendPending plcRecordExtendPending = new PlcRecordExtendPending();
                plcRecordExtendPending.setType(Constants.PTP);
                Map<String, String> caseParam = new HashMap<>();
                caseParam.put(Constants.PHONE_CODE, phoneCode);
                caseParam.put(Constants.CHECK_AT, DateUtils.convert2Str(checkAt, DateUtils.YMDHMS2));
                plcRecordExtendPending.setCaseParam(JSON.toJSONString(caseParam));
                plcRecordExtendPending.setCaseNumber(caseNumber);
                recordExtendPendingRepository.save(plcRecordExtendPending);
            }
        }finally {
            distributedLock.unlock(lockKey);
        }

    }



    public String getUpdatePhoneCodeRedisKey(String caseNumber){
        return  Constants.UPDATE_PHONE_CODE_LOCK + caseNumber;
    }


    public void saveCaseInfoExtendByMq(String uid, String phoneCode, Date checkAt){
        //判断checkAt 是否在当天
        DateTime startTime = DateUtil.beginOfDay(new Date());
        DateTime endTime = DateUtil.endOfDay(new Date());
        boolean bool = DateUtil.isIn(checkAt,startTime,endTime);

        if(!bool){
            return;
        }
        //判断电话码是否存在
        PhoneCode phoneCodeInfo = phoneCodeRepository.queryPhoneCodeByStatus(phoneCode);
        if(phoneCodeInfo==null) {
            return;
        }
        //根据uid来获取caseInfo
        CaseInfo caseInfo = caseInfoRepository.findByUid(uid);
        if(caseInfo==null){
            return;
        }
        //判断caseinfo的时间
        if(DateUtil.compare(checkAt,caseInfo.getLatelyFollowupTime())>0){
            caseInfoRepository.updateFollowupTimeAndPhoneCode(caseInfo.getCaseNumber(), checkAt, phoneCode);
        }
        //判断电话码是否承诺还款
        if(!State.YES.equals(phoneCodeInfo.getPtpStatus())){
            return;
        }
        //判断caseInfoRecord 是否存在
        CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(caseInfo.getCaseNumber());
        saveCaseInfoExtend(caseInfo.getCaseNumber(), phoneCode, checkAt, caseInfoRecord == null ? null : caseInfoRecord.getId());
        //发消息
        if(caseInfoRecord!=null){
            saveMsgNotice(caseInfoRecord,checkAt);
        }
    }

    public void saveMsgNotice(CaseInfoRecord caseInfoRecord,Date checkAt){
        List<MsgNotice> msgNoticeList = new ArrayList<>();

        if(caseInfoRecord.getCurrentCollectorId()!=null){
            MsgNotice msgNotice = bulidMsgNotice(caseInfoRecord,checkAt);
            msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
            msgNoticeList.add(msgNotice);
        }

        if(caseInfoRecord.getAssistCollectorId()!=null){
            MsgNotice msgNotice = bulidMsgNotice(caseInfoRecord,checkAt);
            msgNotice.setUserId(caseInfoRecord.getAssistCollectorId());
            msgNoticeList.add(msgNotice);
        }
        if(CollectionUtils.isNotEmpty(msgNoticeList)){
            msgNoticeService.sendAsyncMsg(msgNoticeList);

        }

    }

    public MsgNotice bulidMsgNotice(CaseInfoRecord caseInfoRecord,Date checkAt){
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        msgNotice.setCustomerName(caseInfoRecord.getCaseInfo().getCustomerName());

        msgNotice.setNoticeTime(checkAt);
        msgNotice.setMsgName(NoticeMsgName.REPAY_APPOINTMENT);
        msgNotice.setMsgType(NoticeMsgType.REPAY_APPOINTMENT);
        msgNotice.setMsgContent("客户\""+caseInfoRecord.getCaseInfo().getCustomerName()+"\""
                + String.format(Constant.MSG_FORMAT, caseInfoRecord.getCaseInfo().getCaseNumber())+
                "AI预约还款时间"+DateUtil.formatDateTime(checkAt)+"，请跟进！");
        return msgNotice;
    }

    public void matchCaseInfoRecord(){
        //走配置
        int num =configs.getPhoneCodeMaxNum();
        String key = Constants.CASE_EXTEND_UPDATE_REDIS + "-maxId";
        String oldMaxId = String.valueOf(jacksonObjectRedisTemplate.opsForValue().get(key));
        if(StringUtils.isBlank(oldMaxId)||"null".equals(oldMaxId)){
            oldMaxId="0";
        }
        List<PlcRecordExtendPending> extendList = new ArrayList<>();
        if("0".equals(oldMaxId)){
            extendList.addAll(recordExtendPendingRepository.queryCaseNumberByLimit(num));
        }else{
            extendList.addAll(recordExtendPendingRepository.queryCaseNumberById(Long.parseLong(oldMaxId),num));
        }
        if(CollectionUtils.isEmpty(extendList)){
            jacksonObjectRedisTemplate.opsForValue().set(key, "0", 1L, TimeUnit.DAYS);
            return;
        }
        if(extendList.size()<num){
            jacksonObjectRedisTemplate.opsForValue().set(key, "0", 1L, TimeUnit.DAYS);
        }else{
            Long maxId = extendList.stream().map(PlcRecordExtendPending::getId).max(Long::compareTo).get();
            jacksonObjectRedisTemplate.opsForValue().set(key, maxId.toString(), 1L, TimeUnit.DAYS);
        }
        DateTime startTime = DateUtil.beginOfDay(new Date());
        extendList.forEach(v -> {
            String caseParam = v.getCaseParam();
            if (StringUtils.isNotBlank(caseParam)) {
                JSONObject jsonObject = JSON.parseObject(caseParam);
                Date checkAt = jsonObject.getDate(Constants.CHECK_AT);
                if(DateUtil.compare(checkAt, startTime) >= 0) {
                    CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(v.getCaseNumber());
                    if(caseInfoRecord != null){
                        PlcCaseInfoRecordExt caseInfoRecordExt = caseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc(v.getCaseNumber());
                        if (caseInfoRecordExt != null) {
                            if(Objects.equals(caseInfoRecordExt.getCaseInfoRecordId(), caseInfoRecord.getId())){
                                // 存在且recordId一致
                                if(caseInfoRecordExt.getPtpUpdateAt() != null){
                                    //存在且recordId一致 ,ptp时间不为空
                                    if(DateUtil.compare(checkAt, caseInfoRecordExt.getPtpUpdateAt()) >= 0){
                                        // pending表ptp时间大于备注表ptp时间  更新
                                        caseInfoRecordExt.setPtpCode(jsonObject.getString(Constants.PHONE_CODE));
                                        caseInfoRecordExt.setPtpUpdateAt(checkAt);
                                        caseInfoRecordExtRepository.save(caseInfoRecordExt);
                                        msgNoticeService.sendAsyncMsg(buildMsgNotice(caseInfoRecord, checkAt));
                                    }
                                }else {
                                    //存在且recordId一致 ,ptp时间为空 更新
                                    caseInfoRecordExt.setPtpCode(jsonObject.getString(Constants.PHONE_CODE));
                                    caseInfoRecordExt.setPtpUpdateAt(checkAt);
                                    caseInfoRecordExtRepository.save(caseInfoRecordExt);
                                    msgNoticeService.sendAsyncMsg(buildMsgNotice(caseInfoRecord, checkAt));
                                }
                            }else {
                                // 存在且recordId不一致
                                caseInfoRecordExtRepository.delete(caseInfoRecordExt);
                                PlcCaseInfoRecordExt plcCaseInfoRecordExt = new PlcCaseInfoRecordExt();
                                plcCaseInfoRecordExt.setCaseNumber(v.getCaseNumber());
                                plcCaseInfoRecordExt.setCaseInfoRecordId(caseInfoRecord.getId());
                                plcCaseInfoRecordExt.setPtpCode(jsonObject.getString(Constants.PHONE_CODE));
                                plcCaseInfoRecordExt.setPtpUpdateAt(checkAt);
                                caseInfoRecordExtRepository.save(plcCaseInfoRecordExt);
                                msgNoticeService.sendAsyncMsg(buildMsgNotice(caseInfoRecord, checkAt));
                            }
                        }else {
                            PlcCaseInfoRecordExt plcCaseInfoRecordExt = new PlcCaseInfoRecordExt();
                            plcCaseInfoRecordExt.setCaseNumber(v.getCaseNumber());
                            plcCaseInfoRecordExt.setCaseInfoRecordId(caseInfoRecord.getId());
                            plcCaseInfoRecordExt.setPtpCode(jsonObject.getString(Constants.PHONE_CODE));
                            plcCaseInfoRecordExt.setPtpUpdateAt(checkAt);
                            caseInfoRecordExtRepository.save(plcCaseInfoRecordExt);
                            msgNoticeService.sendAsyncMsg(buildMsgNotice(caseInfoRecord, checkAt));
                        }
                        recordExtendPendingRepository.deleteById(v.getId());
                    }
                }else {
                    recordExtendPendingRepository.deleteById(v.getId());
                }
             }
        });
    }


    public List<MsgNotice> buildMsgNotice(CaseInfoRecord caseInfoRecord,Date checkAt){
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        if(caseInfoRecord.getCurrentCollectorId()!=null){
            MsgNotice msgNotice = bulidMsgNotice(caseInfoRecord,checkAt);
            msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
            msgNoticeList.add(msgNotice);
        }
        if(caseInfoRecord.getAssistCollectorId()!=null){
            MsgNotice msgNotice = bulidMsgNotice(caseInfoRecord,checkAt);
            msgNotice.setUserId(caseInfoRecord.getAssistCollectorId());
            msgNoticeList.add(msgNotice);
        }
        return msgNoticeList;
    }

    public ResEntity getPhoneCodeList(PhoneCodeRequest phoneCodeRequest) {
        PhoneCodeListResponse phoneCodeListResponse = new PhoneCodeListResponse();
        List<PhoneCodeListResponse.PhoneCodeListDTO> phoneCodeListDTOList = new ArrayList<>();
        BooleanBuilder booleanBuilder = phoneCodeRequest.generateQueryBuilder();
        //只查可见的
        booleanBuilder.and(QPhoneCode.phoneCode.visible.eq(1));
        Iterable<PhoneCode> phoneCodeIter = phoneCodeRepository.findAll(booleanBuilder, new Sort(Sort.Direction.ASC,"priority"));
        if (IterableUtils.isEmpty(phoneCodeIter)) {
            return new ResEntity().setData(phoneCodeListResponse);
        }
        Map<State, List<PhoneCode>> phoneCodeList =
                IterableUtils.toList(phoneCodeIter).stream().collect(Collectors.groupingBy(PhoneCode::getIsCanContactSelf));
        List<PhoneCode> self = phoneCodeList.get(State.YES);
        List<PhoneCode> other = phoneCodeList.get(State.NO);
        Type type = new TypeToken<List<PhoneCodeModel>>() {
        }.getType();
        Date now = new Date();
        if (CollectionUtils.isNotEmpty(self)) {
            List<PhoneCodeModel> phoneCodeModel = modelMapper.map(self, type);
            phoneCodeModel.forEach(v -> v.setSystemTime(now));
            phoneCodeListDTOList.add(PhoneCodeListResponse.PhoneCodeListDTO.builder().title(Constants.SELF).data(phoneCodeModel).build());
        }
        if (CollectionUtils.isNotEmpty(other)) {
            List<PhoneCodeModel> phoneCodeModel = modelMapper.map(other, type);
            phoneCodeModel.forEach(v -> v.setSystemTime(now));
            phoneCodeListDTOList.add(PhoneCodeListResponse.PhoneCodeListDTO.builder().title(Constants.OTHER).data(phoneCodeModel).build());
        }
        phoneCodeListResponse.setPhoneCodeListDTO(phoneCodeListDTOList);
        if (StringUtils.isNotBlank(phoneCodeRequest.getCaseNumber())) {
            boolean exists = caseInfoRecordRepository.exists(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(phoneCodeRequest.getCaseNumber()));
            phoneCodeListResponse.setDistribute(exists);
        }
        return new ResEntity().setData(phoneCodeListResponse);
    }
}
