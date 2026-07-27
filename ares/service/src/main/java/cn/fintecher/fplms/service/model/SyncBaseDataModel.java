package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.entity.domain.*;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.Set;


@Data
public class SyncBaseDataModel {

    private Set<Personal> personalSet;
    private Set<EnterpriseInfo> enterpriseInfoSet;
    private Set<PersonalContact> contactSet;
    private Set<PersonalAddress> addressSet;
    private Set<LoanInfo> loanInfoSet;
    private Set<CaseInfo> caseInfoSet;
    private Set<CaseInfoRecord> caseInfoRecordSet;
    private Set<DecisionEnginePushRecord> enginePushRecordSet;
    private Set<CaseTurnRecord> caseTurnRecordSet;

    private List<String> caseNumbers;



    private Map<String, String> strMap;
    private Map<String, Personal> allPersonalMap;
    private Map<String, Personal> oldPersonalMap;
    private Map<String, CaseInfo> oldCaseInfoMap;
    private Map<String, LoanInfo> oldLoanInfoMap;
    private Map<String, DecisionEnginePushRecord> preEnginePushRecordMap;
    private Map<String, RuleCode> queueMap;
    private Map<String, CaseInfoRecord> oldCaseInfoRecordMap;


}
