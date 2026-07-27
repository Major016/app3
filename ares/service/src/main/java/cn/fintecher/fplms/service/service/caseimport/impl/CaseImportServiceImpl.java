package cn.fintecher.fplms.service.service.caseimport.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.SystemParam;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.CaseImportManualRequest;
import cn.fintecher.fplms.service.model.response.CaseImportManualResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PlcAiToManualRecordRepository;
import cn.fintecher.fplms.service.repository.RuleCodeRepository;
import cn.fintecher.fplms.service.repository.SystemParamRepository;
import cn.fintecher.fplms.service.service.CaseInfoService;
import cn.fintecher.fplms.service.service.caseimport.CaseImportService;
import cn.fintecher.fplms.service.service.caseimport.enums.CaseImportSceneEnum;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
public class CaseImportServiceImpl implements CaseImportService {
    @Autowired
    private Configs configs;

    @Autowired
    private CaseInfoService caseInfoService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private PlcAiToManualRecordRepository plcAiToManualRecordRepository;

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    @Autowired
    private SystemParamRepository systemParamRepository;

    /**
     * 案件导入并转人工业务实现
     * 目前scene只有AI转人工这一种场景，未来有更多场景可用策略模式
     */
    @Override
    public CaseImportManualResponse caseToManual(CaseImportManualRequest request) {
        CaseImportManualResponse caseImportManualResponse = new CaseImportManualResponse();
        caseImportManualResponse.setBizNo(request.getBizNo());
        //是否在时间窗口
        SystemParam aiImportTransferTime = systemParamRepository.findFirstByParamCodeAndParamStatus(Constants.AI_IMPORT_TRANSFER_TIME, CommonState.ENABLED);
        if (aiImportTransferTime == null) {
            caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
            caseImportManualResponse.setMessage("时间窗口未配置:" + request.getBizNo());
            return caseImportManualResponse;
        }
        if (!isOnTime(aiImportTransferTime.getParamValue())) {
            caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
            caseImportManualResponse.setMessage("不在时间窗口内:" + request.getBizNo());
            return caseImportManualResponse;
        }
        // 幂等校验
        String lock = getLock(request);
        if(lock == null){
            caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
            caseImportManualResponse.setMessage("客户号或uid为空:" + request.getBizNo());
            return caseImportManualResponse;
        }
        distributedLock.lock(lock);
        try {
            // 幂等校验
            Optional<PlcAiToManualRecord> recordOpt = plcAiToManualRecordRepository.findOne(QPlcAiToManualRecord.plcAiToManualRecord.bizNo.eq(request.getBizNo()));
            if (recordOpt.isPresent()) {
                caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
                caseImportManualResponse.setMessage("重复的bizNo:" + request.getBizNo());
                return caseImportManualResponse;
            }
            PlcAiToManualRecord aiToManualRecord = getAiToManualRecord(request);
            if (aiToManualRecord != null) {
                caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
                if (StringUtils.isNotBlank(request.getCaseNumber())) {
                    caseImportManualResponse.setMessage("该caseNumber已存在待分配任务:" + request.getCaseNumber());
                }else {
                    caseImportManualResponse.setMessage("该uid已存在待分配任务:" + request.getUid());
                }
                return caseImportManualResponse;
            }
            CaseInfo caseInfo=null;
            if (Objects.equals(request.getScene(), CaseImportSceneEnum.AI.getCode())) {
                caseInfo = checkAI(request, caseImportManualResponse);
                if (caseInfo == null) {
                    return caseImportManualResponse;
                }
            }
            if(StringUtils.equalsAny(request.getScene(), CaseImportSceneEnum.AIPLANT.getCode(), CaseImportSceneEnum.REAL_TIME.getCode())){
                caseInfo = checkAiplant(request, caseImportManualResponse);
                if (caseInfo == null) {
                    return caseImportManualResponse;
                }
            }
            // 设置http请求头uid,方便后续作confPlus的灰度
            ParameterThreadLocal.setUid(caseInfo.getUid());
            //根据场景做灰度判断
            if(configs.getGrayscaleScenes().contains(request.getScene())){
                // 灰度判断,不为1则直接返回成功
                if (!Objects.equals(configs.getAresCaseAiImportTransferTestFilter(), 1)) {
                    caseImportManualResponse.setCode(200);
                    caseImportManualResponse.setMessage("成功");
                    return caseImportManualResponse;
                }
            }
            // 没有规则码不处理
            if (StringUtils.isBlank(caseInfo.getRuleCode())) {
                caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
                caseImportManualResponse.setMessage("该案件" + request.getCaseNumber() + "没有对应规则码");
                return caseImportManualResponse;
            }

            RuleCode ruleCode = ruleCodeRepository.findFirstByRuleCodeAndStatus(caseInfo.getRuleCode(), CommonState.ENABLED);
            if (ruleCode == null) {
                caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
                if (StringUtils.isNotBlank(request.getCaseNumber())) {
                    caseImportManualResponse.setMessage("该案件caseNumber:" + request.getCaseNumber() + "规则码没有启用");
                }else {
                    caseImportManualResponse.setMessage("该案件uid:" + request.getUid() + "规则码没有启用");
                }
                return caseImportManualResponse;
            }
            if (configs.getAresAiToManualCheckRuleCategory() == 1) {
                if (!StringUtils.equals(ruleCode.getRuleCategory().name(), RuleCategory.AI.name())) {
                    caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
                    caseImportManualResponse.setMessage("该案件uid" + request.getUid() + "规则码非AI类型");
                    return caseImportManualResponse;
                }
            }
            PlcAiToManualRecord plcAiToManualRecord = new PlcAiToManualRecord();
            plcAiToManualRecord.setScene(request.getScene());
            plcAiToManualRecord.setBizNo(request.getBizNo());
            plcAiToManualRecord.setUid(caseInfo.getUid());
            plcAiToManualRecord.setRuleCode(caseInfo.getRuleCode());
            plcAiToManualRecord.setCaseNumber(caseInfo.getCaseNumber());
            plcAiToManualRecord.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED.name());
            if (Objects.nonNull(request.getSceneInfo())) {
                request.getSceneInfo().put(Constants.AI_SUPPLIER_CODE, ruleCode.getAiSupplierCode());
                plcAiToManualRecord.setExtendInfo(request.getSceneInfo().toJSONString());
            } else {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(Constants.AI_SUPPLIER_CODE, ruleCode.getAiSupplierCode());
                plcAiToManualRecord.setExtendInfo(jsonObject.toJSONString());
            }
            plcAiToManualRecordRepository.save(plcAiToManualRecord);
            caseImportManualResponse.setCode(200);
            caseImportManualResponse.setMessage("成功");
            return caseImportManualResponse;
        }catch (Exception e){
            log.error("AI转人工接口异常", e);
            caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
            caseImportManualResponse.setMessage("案件流水导入异常");
            return caseImportManualResponse;
        } finally{
            // 解锁
            distributedLock.unlock(lock);
        }
    }

    private PlcAiToManualRecord getAiToManualRecord(CaseImportManualRequest request) {
        Date currentDay = DateUtils.currentDay();
        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            return plcAiToManualRecordRepository.findFirstByCaseNumberAndAllocatedStatusAndCreatedAtAfter(request.getCaseNumber(), AllocatedStatus.TO_BE_DISTRIBUTED.name(), currentDay);
        }
        if (StringUtils.isNotBlank(request.getUid())) {
            return plcAiToManualRecordRepository.findFirstByUidAndAllocatedStatusAndCreatedAtAfter(request.getUid(), AllocatedStatus.TO_BE_DISTRIBUTED.name(), currentDay);
        }
        return null;
    }

    private String getLock(CaseImportManualRequest request) {
        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            return DistributedLockConstant.AI_TRANSFER_LOCK + request.getCaseNumber();
        }
        if (StringUtils.isNotBlank(request.getUid())) {
            return DistributedLockConstant.AI_TRANSFER_LOCK + request.getUid();
        }
        return null;
    }

    CaseInfo checkAI(CaseImportManualRequest request, CaseImportManualResponse caseImportManualResponse){
        if(StringUtils.isNotBlank(request.getCaseNumber())){
            CaseInfo caseInfo = caseInfoService.findCaseInfo(request.getCaseNumber());
            if (Objects.isNull(caseInfo)) {
                log.error("案件流水导入案件号错误,不存在的案件号:{}", request.getCaseNumber());
                caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
                caseImportManualResponse.setMessage("不存在的案件号:" + request.getCaseNumber());
                return null;
            }
            // 判断逾期天数是否为配置的天数
            if (!configs.getAresAiTransferOverDueDays().contains(caseInfo.getOverdueDays() + "")) {
                log.error("该案件逾期天数为:{},不为:{} 天", caseInfo.getOverdueDays(), configs.getAresAiTransferOverDueDays());
                caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
                caseImportManualResponse.setMessage("该案件逾期天数为" + caseInfo.getOverdueDays() + ",不为" + configs.getAresAiTransferOverDueDays() + "天");
                return null;
            }
            return caseInfo;
        }else if(StringUtils.isNotBlank(request.getUid())){
            CaseInfo caseInfo = caseInfoService.findCaseInfoByUid(request.getUid());
            if (Objects.isNull(caseInfo)) {
                log.error("案件流水导入uid错误,不存在的uid:{}", request.getUid());
                caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
                caseImportManualResponse.setMessage("不存在的uid:" + request.getUid());
                return null;
            }
            // 判断逾期天数是否为配置的天数
            if (!configs.getAresAiTransferOverDueDays().contains(caseInfo.getOverdueDays() + "")) {
                log.error("该案件逾期天数为:{},不为:{} 天", caseInfo.getOverdueDays(), configs.getAresAiTransferOverDueDays());
                caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
                caseImportManualResponse.setMessage("该案件逾期天数为" + caseInfo.getOverdueDays() + ",不为" + configs.getAresAiTransferOverDueDays() + "天");
                return null;
            }
            return caseInfo;
        }else {
            log.error("老AI实时转人工uid不能为空，该次请求的流水号为:{}", request.getBizNo());
            caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
            caseImportManualResponse.setMessage("请求的流水号为:{},客户号或uid不能为空！" + request.getBizNo());
            return null;
        }
    }


    CaseInfo checkAiplant(CaseImportManualRequest request, CaseImportManualResponse caseImportManualResponse){
        if(StringUtils.isBlank(request.getUid()) || StringUtils.isBlank(request.getBizNo())){
            log.error("智催平台时转人工客户uid或者BizNo不能为空，该次请求的流水号为:{}", request.getBizNo());
            caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
            caseImportManualResponse.setMessage("请求的流水号为:"+ request.getBizNo() +",客户uid或者BizNo不能为空！");
            return null;
        }else{
            CaseInfo caseInfo = caseInfoRepository.findOne(new BooleanBuilder().and(QCaseInfo.caseInfo.uid.eq(request.getUid()))).orElse(null);
            if (Objects.isNull(caseInfo)) {
                log.error("案件流水导入uid号错误,不存在的uid:{}", request.getUid());
                caseImportManualResponse.setCode(ErrorResponseConstant.AI_TO_MANUAL_CHECK_ERROR_CODE);
                caseImportManualResponse.setMessage("不存在的uid:" + request.getUid());
                return null;
            }
            return caseInfo;
        }
    }

    private boolean isOnTime(String aiImportTransferTime) {
        String[] split = aiImportTransferTime.split("-");
        DateTime startTime = new DateTime(split[0]);
        DateTime endTime = new DateTime(split[1]);
        Date now = new Date();
        if (now.before(startTime) || now.after(endTime)) {
            log.info("AI转人工分案不在时间窗口内，当前时间：{}", DateUtils.convert2Str(now, DateUtils.YMDHMS2));
            return false;
        }
        return true;
    }

}
