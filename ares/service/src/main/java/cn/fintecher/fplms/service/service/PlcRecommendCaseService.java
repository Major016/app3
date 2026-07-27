package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.entity.domain.QPlcRecommendCase;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @Author: jian.li
 * @Description: 内催案件案件操作
 * @Date 2018/10/10
 */
@Transactional
@Service("plcRecommendCaseService")
public class PlcRecommendCaseService {
    @Autowired
    private JPAQueryFactory jpaQueryFactory;

    public List<CaseInfo> caseInfosByRuleCode(String ruleCode, String batchNo) {
        QPlcRecommendCase plcRecommendCase = QPlcRecommendCase.plcRecommendCase;
        QCaseInfo caseInfo = QCaseInfo.caseInfo;
        Date today = new Date();
        return jpaQueryFactory.select(
                        Projections.bean(
                                CaseInfo.class,
                                caseInfo.id,
                                caseInfo.caseNumber,
                                caseInfo.totalOverdueAmount,
                                caseInfo.overdueDays,
                                caseInfo.uid,
                                caseInfo.totalUnpaidAmount,
                                caseInfo.totalUnpaidPrincipal
                        )
                )
                .from(plcRecommendCase).innerJoin(caseInfo).on(caseInfo.caseNumber.eq(plcRecommendCase.caseNumber))
                .where(plcRecommendCase.ruleCode.eq(ruleCode)
                        .and(plcRecommendCase.batchNo.eq(batchNo))
                        .and(caseInfo.allocatedStatus.eq(AllocatedStatus.TO_BE_DISTRIBUTED)))
                .fetchResults().getResults();
    }

    public String caseNumbers(CaseInfoRecord caseInfoRecord) {
        return caseInfoRecord.getCaseInfo().getCaseNumber();
    }

}
