package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.Education;
import cn.fintecher.fplms.common.enums.Marital;
import cn.fintecher.fplms.common.enums.PersonalType;
import cn.fintecher.fplms.common.utils.EnumUtil;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

@Service
public class AsyncSubService {
    private static final Logger logger = LoggerFactory.getLogger(AsyncSubService.class);

    @Async
    CompletableFuture<List<String>> callLoanTask(List<PlcLoanTemp> loanTempList, SyncBaseDataModel dataModel) {
        List<String> stringList = Lists.newArrayList();

        loanTempList.forEach(loanTemp -> {
            saveLoanInfoBase(loanTemp, dataModel);
            stringList.add(loanTemp.getLoanNo());
        });

        return CompletableFuture.completedFuture(stringList);
    }

    private void saveLoanInfoBase(PlcLoanTemp model, SyncBaseDataModel dataModel) {
        LoanInfo loanInfo = dataModel.getOldLoanInfoMap().get(model.getLoanNo());
        Long loanId = null;
        if (Objects.isNull(loanInfo)) {
            loanInfo = new LoanInfo();
        } else {
            loanId = loanInfo.getId();
        }
        MyBeanUtils.copyPropertiesIgnoreNull(model, loanInfo);
        loanInfo.setId(loanId);
        dataModel.getLoanInfoSet().add(loanInfo);
    }

    @Async
    CompletableFuture<List<String>> callContactTask(List<PlcPersonalContactTemp> personalContactTempList, SyncBaseDataModel dataModel) {
        List<String> returnList = Lists.newArrayList();

        personalContactTempList.forEach(personalContactTemp -> {
            savePersonalContactInfo(personalContactTemp, dataModel);
            returnList.add(personalContactTemp.getPersonalNo());
        });

        return CompletableFuture.completedFuture(returnList);
    }

    /**
     * 更新客户联系人信息
     *
     * @param contactTemp
     * @param dataModel
     */
    private void savePersonalContactInfo(PlcPersonalContactTemp contactTemp, SyncBaseDataModel dataModel) {
        logger.info("Logger Info{}:{}", this.getClass().getName(), "savePersonalContactInfo");
    }


    @Async
    public CompletableFuture<List<String>> callPersonalTask(List<PlcPersonalTemp> personalTemps, SyncBaseDataModel model) {
        List<String> returnList = Lists.newArrayList();
        for (PlcPersonalTemp personalTemp : personalTemps) {
            savePersonalInfo(personalTemp, model);
            returnList.add(personalTemp.getPersonalNo());
        }
        return CompletableFuture.completedFuture(returnList);
    }

    /**
     * 客户核心信息
     */
    private void savePersonalInfo(PlcPersonalTemp personalTemp, SyncBaseDataModel model) {
        Personal personal = model.getOldPersonalMap().get(personalTemp.getPersonalNo());
        Long personalId = null;
        if (Objects.isNull(personal)) {
            personal = new Personal();
            personal.setTimeCreated(new Date());
        } else {
            personalId = personal.getId();
        }
        MyBeanUtils.copyPropertiesIgnoreNull(personalTemp, personal);
        personal.setId(personalId);
        personal.setPersonalType((PersonalType) EnumUtil.getEnumByKey("PersonalType", personalTemp.getPersonalType()));
        personal.setEducation((Education) EnumUtil.getEnumByKey("Education", personalTemp.getEducation()));
        personal.setMarital((Marital) EnumUtil.getEnumByKey("Marital", personalTemp.getMarital()));
        if (model.getStrMap().containsKey(personalTemp.getPersonalNo())) {
            personal.setMobileNo(model.getStrMap().get(personalTemp.getPersonalNo()));
        }
        if (StringUtils.isEmpty(personalTemp.getEmail())) {
            personal.setEmailFlag(CommonFlag.NO);
        }
        if (StringUtils.isEmpty(personalTemp.getWechat())) {
            personal.setWechatNoFlag(CommonFlag.NO);
        }
        personal.setTimeModified(new Date());
        setEnterpriseInfo(personalTemp, personal, model);
        model.getPersonalSet().add(personal);
        model.getAllPersonalMap().put(personal.getPersonalNo(), personal);
    }

    private void setEnterpriseInfo(PlcPersonalTemp personalTemp, Personal personal, SyncBaseDataModel model) {
        if (PersonalType.ENTERPRISE.name().equals(personalTemp.getPersonalType())) {
            EnterpriseInfo enterpriseInfo = personal.getEnterpriseInfo();
            Long enterpriseId = null;
            if (Objects.isNull(enterpriseInfo)) {
                enterpriseInfo = new EnterpriseInfo();
                enterpriseInfo.setTimeCreated(new Date());
            } else {
                enterpriseId = enterpriseInfo.getId();
            }
            MyBeanUtils.copyProperties(personalTemp, enterpriseInfo);
            enterpriseInfo.setId(enterpriseId);
            enterpriseInfo.setTimeModified(new Date());
            model.getEnterpriseInfoSet().add(enterpriseInfo);
            personal.setEnterpriseInfo(enterpriseInfo);
        }
    }

    @Async
    CompletableFuture<List<String>> callCaseTask(List<PlcAccountTemp> tempList, SyncBaseDataModel dataModel) {
        List<String> stringList = Lists.newArrayList();
        for (PlcAccountTemp model : tempList) {
            if (!dataModel.getAllPersonalMap().containsKey(model.getPersonalNo())) {
                continue;
            }
            saveCaseInfoBase(model, dataModel);
            stringList.add(model.getAccountNo());
        }
        return CompletableFuture.completedFuture(stringList);
    }


    /**
     * 更新案件和信信息
     */
    private void saveCaseInfoBase(PlcAccountTemp model, SyncBaseDataModel dataModel) {
        CaseInfo caseInfo = dataModel.getOldCaseInfoMap().get(model.getAccountNo());
        Long caseId = null;
        if (Objects.isNull(caseInfo)) {
            caseInfo = new CaseInfo();
        } else {
            caseId = caseInfo.getId();
        }
        MyBeanUtils.copyPropertiesIgnoreNull(model, caseInfo);
        caseInfo.setId(caseId);
        setCommonCaseInfo(model, caseInfo, dataModel);
        dataModel.getCaseInfoSet().add(caseInfo);
    }

    private void setCommonCaseInfo(PlcAccountTemp temp, CaseInfo info, SyncBaseDataModel dataModel) {
        info.setCaseNumber(temp.getAccountNo());
        info.setBatchNumber(temp.getBatchNo());
        //处理逾期期数
        computeOverduePeriod(info);
        Personal personal = dataModel.getAllPersonalMap().get(temp.getPersonalNo());
        if (Objects.nonNull(personal)) {

        }
        CaseInfoRecord caseInfoRecord = dataModel.getOldCaseInfoRecordMap().get(info.getCaseNumber());
        if (null != caseInfoRecord) {

        }
    }

    private void computeOverduePeriod(CaseInfo info) {

    }

}
