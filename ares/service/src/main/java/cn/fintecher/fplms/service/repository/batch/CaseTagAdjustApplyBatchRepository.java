package cn.fintecher.fplms.service.repository.batch;

import cn.fintecher.fplms.entity.domain.CaseTagAdjustApply;
import cn.fintecher.fplms.service.repository.CaseTagAdjustApplyRepository;
import com.google.common.collect.Iterables;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 标签调整-批量
 *
 * @author shijianpeng
 */
@Repository
public class CaseTagAdjustApplyBatchRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * 批量插入
     *
     * @param caseTagAdjustApplyList caseTagAdjustApplyList
     * @param pageSize 每页大小
     * @return int
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchPageInsert(List<CaseTagAdjustApply> caseTagAdjustApplyList, int pageSize) {
        Iterable<List<CaseTagAdjustApply>> caseTagAdjustApplyIterable = Iterables.partition(caseTagAdjustApplyList, pageSize);
        AtomicInteger count = new AtomicInteger();
        caseTagAdjustApplyIterable.forEach(list -> {
            count.addAndGet(this.batchInsert(list));
        });
        return count.get();
    }

    /**
     * 批量插入
     *
     * @param caseTagAdjustApplyList caseTagAdjustApplyList
     * @return int
     */
    public int batchInsert(List<CaseTagAdjustApply> caseTagAdjustApplyList) {
        String sql = this.assembleInsertSql(caseTagAdjustApplyList);
        Query query = entityManager.createNativeQuery(sql);
        int paramIndex = 1;
        for (CaseTagAdjustApply caseTagAdjustApply : caseTagAdjustApplyList) {
            query.setParameter(paramIndex++, caseTagAdjustApply.getAddTagIds());
            query.setParameter(paramIndex++, caseTagAdjustApply.getAddTagNames());
            query.setParameter(paramIndex++, caseTagAdjustApply.getAgentCode());
            query.setParameter(paramIndex++, caseTagAdjustApply.getAgentId());
            query.setParameter(paramIndex++, caseTagAdjustApply.getAgentName());
            query.setParameter(paramIndex++, caseTagAdjustApply.getApplyNo());
            query.setParameter(paramIndex++,
                    Optional.ofNullable(caseTagAdjustApply.getApplyStatus()).map(Enum::name).orElse(null));
            query.setParameter(paramIndex++, caseTagAdjustApply.getCaseNumber());
            query.setParameter(paramIndex++, caseTagAdjustApply.getCreatedAt());
            query.setParameter(paramIndex++, caseTagAdjustApply.getCustomerName());
            query.setParameter(paramIndex++, caseTagAdjustApply.getDelTagIds());
            query.setParameter(paramIndex++, caseTagAdjustApply.getDelTagNames());
            query.setParameter(paramIndex++, caseTagAdjustApply.getIdCard());
            query.setParameter(paramIndex++,
                    Optional.ofNullable(caseTagAdjustApply.getIsUpload()).map(Enum::name).orElse(null));
            query.setParameter(paramIndex++, caseTagAdjustApply.getMaintainDate());
            query.setParameter(paramIndex++, caseTagAdjustApply.getNote());
            query.setParameter(paramIndex++, caseTagAdjustApply.getPersonalId());
            query.setParameter(paramIndex++, caseTagAdjustApply.getPhoneNo());
            query.setParameter(paramIndex++, caseTagAdjustApply.getReviewerCode());
            query.setParameter(paramIndex++, caseTagAdjustApply.getReviewerDate());
            query.setParameter(paramIndex++, caseTagAdjustApply.getReviewerId());
            query.setParameter(paramIndex++, caseTagAdjustApply.getReviewerName());
            query.setParameter(paramIndex++, caseTagAdjustApply.getUpdatedAt());
            query.setParameter(paramIndex++, caseTagAdjustApply.getTenantCode());
        }
        return query.executeUpdate();
    }

    /**
     * 组装插入SQL
     *
     * @param caseTagAdjustApplyList caseTagAdjustApplyList
     * @return String
     */
    private String assembleInsertSql(List<CaseTagAdjustApply> caseTagAdjustApplyList) {
        StringBuilder sb = new StringBuilder();
        sb.append(CaseTagAdjustApplyRepository.INSERT_SQL);
        for (int i = 0; i < caseTagAdjustApplyList.size(); i++) {
            sb.append(CaseTagAdjustApplyRepository.INSERT_VALUES_SQL + ",");
        }
        return sb.substring(0, sb.length() - 1);
    }

}
