package cn.fintecher.fplms.service.service;

import cn.caijiajia.callassist.common.vo.CallAssistResultVo;
import cn.fintecher.fplms.common.bo.PredictCallPushCaseResultMsg;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.OperatorType;
import cn.fintecher.fplms.common.enums.TaskStatus;
import cn.fintecher.fplms.common.model.request.CaseAndContactInfoResp;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.InnerssoUser;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.response.PredictCallBlackListResultResp;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xiongzixuan.
 * @date 2022/2/21.
 */
@Service
@Slf4j
public class PredictCallCommonInfoService {

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private ManualDayJobRepository manualDayJobRepository;

    @Autowired
    private PlcRedAlertService plcRedAlertService;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private CallAssistService callAssistService;

    @Autowired
    private InnerssoUserRepository innerssoUserRepository;
    /**
     * 查询案件当天最近的电话码
     * @param caseNumber
     * @param phone
     * @return
     */
    public String getLatestPhoneCode(String caseNumber,String phone){
        Date date = DateUtils.currentDay();
        CaseFollowupRecord caseFollowupRecord = caseFollowupRecordRepository.findFirstByCaseNumberAndTargetPhoneAndCreatedAtGreaterThanEqualOrderByUpdatedAtDesc(caseNumber, phone, date);
        return caseFollowupRecord!=null?caseFollowupRecord.getPhoneCode():"";
    }


    /**
     * 预测外呼黑名单结果查询
     * @param caseNumber
     * @param phone
     * @return
     */
    public PredictCallBlackListResultResp getBlackListResult(String caseNumber, String phone, String contactType) {
        PredictCallBlackListResultResp resp = new PredictCallBlackListResultResp();
        List<PersonalContact> personalContacts = personalContactRepository.findByCaseNumberAndContValueAndContactRelationOrderByCreatedAtDesc(caseNumber, phone, contactType);
        resp.setStopPhone(CollectionUtils.isNotEmpty(personalContacts) ? CommonFlag.YES.equals(personalContacts.get(0).getPausePhone()) : false);
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        resp.setRedPhone(checkRedAlert(caseNumber,phone,caseInfo));
        resp.setStopCase(caseInfo!=null?"YES".equals(caseInfo.getStopCollectionStatus()):false);
        return resp;
    }

    public boolean checkRedAlert(String caseNumber, String phone,CaseInfo caseInfo){
        if(switchConfigs.getAresPredictCallSwitch()==0){
            return plcRedAlertService.redAlertExists(phone);
        }else{
            try{
                byte[] sha256 = DigestUtil.sha256(phone);
                String encodeMobile = HexUtil.encodeHexStr(sha256);
                Map<String,Object> paramMap = new HashMap<>();
                paramMap.put("mobile",phone);
                paramMap.put("mobile_sha256",encodeMobile);
                paramMap.put("scene_type",4);
                paramMap.put("uid",caseInfo.getUid());
                paramMap.put("oper_time",DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2));
                paramMap.put("oper_name","system");
                CallAssistResultVo callAssistResultVo = callAssistService.callAssistControl(caseInfo.getUid(),phone,"system","predict_call",paramMap);
                if(!callAssistResultVo.getIsAllowCall()){
                    return true;
                }
            }catch (Exception e){
                log.info("checkRedAlert",e);
            }
            return false;

        }

    }


    public String getZhuCuiCity(String caseNumber){
        String returnCity="";
        CaseInfoRecord caseInfoRecord =  caseInfoRecordRepository.queryByCaseNumber(caseNumber);
        if(ObjectUtil.isNotEmpty(caseInfoRecord)){
            Long currentCollectorId =  caseInfoRecord.getCurrentCollectorId();
            Optional<User> one = userRepository.findById(currentCollectorId);
            if(ObjectUtil.isNotEmpty(one)){
                String uid = one.get().getUserUid();
                List<InnerssoUser> innerssoUsers = innerssoUserRepository.findByUserUidAndIsDeletedAndActive(uid,(byte) 0,(byte)1);
                if(ObjectUtil.isNotEmpty(innerssoUsers)){
                    InnerssoUser innerssoUser = innerssoUsers.get(0);
                    String city = innerssoUser.getCity();
                    if(city.contains("上海")){
                        returnCity = "上海市";
                    }else if(city.contains("重庆")){
                        returnCity = "重庆市";
                    }else if(city.contains("郑州")){
                        returnCity = "郑州市";
                    }else if(city.contains("武汉")){
                        returnCity = "武汉市";
                    }
                }
            }
        }
        return  returnCity;
    }




    /**
     * 查询案件及联系人
     * @param caseNumber
     * @return
     */
    public CaseAndContactInfoResp getCaseAndContactInfo(String caseNumber) {
        // 查询案件逾期金额等信息
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        // 查询联系人信息
        List<Map<String, Object>> contactInfoList = personalContactRepository.listContactInfo(caseNumber);
        List<CaseAndContactInfoResp.ContactInfoVo> contactInfoVos = contactInfoList.stream().map(e ->
                CaseAndContactInfoResp.ContactInfoVo.builder()
                        .contId(Long.parseLong(e.get("id").toString()))
                        .phone((String) e.get("cont_value"))
                        .contactType((String) e.get("contact_relation"))
                        .build()
        ).collect(Collectors.toList());
        return CaseAndContactInfoResp.builder()
                .overdueDays(caseInfo.getOverdueDays())
                .caseStrategyCode(caseInfo.getStrategyCode())
                .totalOverdueAmount(caseInfo.getTotalOverdueAmount())
                .totalUnpaidPrincipal(caseInfo.getTotalUnpaidPrincipal())
                .totalUnpaidAmount(caseInfo.getTotalUnpaidAmount())
                .contactInfoVos(contactInfoVos)
                .build();
    }


    public void receivePredictCallResultMsg(PredictCallPushCaseResultMsg predictCallPushCaseResultMsg) {
        log.info("更新预测外呼补推信息:{}", JSON.toJSONString(predictCallPushCaseResultMsg));
        Optional<ManualDayJobLog> one = manualDayJobRepository.findOne(QManualDayJobLog.manualDayJobLog.operatorType.eq(OperatorType.FORECAST_PUSH_CODE).
                and(QManualDayJobLog.manualDayJobLog.jobLog.like(predictCallPushCaseResultMsg.getBatchNo() + "%")));
        if(one.isPresent()){
            ManualDayJobLog manualDayJobLog = one.get();
            if ("PUSH_SUCCESS".equals(predictCallPushCaseResultMsg.getStatus())) {
                manualDayJobLog.setJobStatus(TaskStatus.SUCCESS);
            }
            StringBuilder jobLog = new StringBuilder();
            jobLog.append(predictCallPushCaseResultMsg.getBatchNo()).append("：");
            jobLog.append("总案件:").append(predictCallPushCaseResultMsg.getTotalCase()).append(", ");
            jobLog.append("推送成功的名单数:").append(predictCallPushCaseResultMsg.getTotalPushSuccess()).append(", ");
            jobLog.append("推送失败的名单数:").append(predictCallPushCaseResultMsg.getTotalPushFail()).append(".");
            manualDayJobLog.setJobLog(jobLog.toString());
            manualDayJobRepository.save(manualDayJobLog);
        }
    }
}
