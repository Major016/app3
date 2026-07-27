package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.entity.domain.QCaseResultInfo;
import cn.fintecher.fplms.service.model.response.TryRunAllotDataSource;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/7/1 20:30
 * @Description:
 */
@Service
public class AllotDataSourceService {
    @Autowired
    private JPAQueryFactory jpaQueryFactory;

    public List<TryRunAllotDataSource> tryRunAllotDataSources(String batchNo,List<String> ruleCodes){
        // 查询分配数据源
        QCaseResultInfo resultInfo = QCaseResultInfo.caseResultInfo;
        QCaseInfo caseInfo = QCaseInfo.caseInfo;
        return jpaQueryFactory.select(
                Projections.bean(
                        TryRunAllotDataSource.class,
                        caseInfo.stopCollectionStatus,
                        caseInfo.totalOverdueAmount,
                        caseInfo.totalUnpaidAmount,
                        caseInfo.totalUnpaidPrincipal,
                        resultInfo.uid,
                        resultInfo.ruleCode,
                        resultInfo.customerNo,
                        resultInfo.smsTemplate,
                        resultInfo.lawTemplate,
                        resultInfo.strategyCode
                )
        )
                .from(resultInfo).innerJoin(caseInfo).on(caseInfo.caseNumber.eq(resultInfo.customerNo))
                .where(resultInfo.ruleCode.in(ruleCodes)
                        .and(resultInfo.batchNo.eq(batchNo)))
                .fetchResults().getResults();
    }

}
