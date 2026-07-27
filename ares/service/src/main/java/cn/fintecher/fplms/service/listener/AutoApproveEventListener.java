package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.service.model.event.AutoApproveEvent;
import cn.fintecher.fplms.service.service.CaseApplyRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.annotation.Resource;

/**
 * 自动审批事件监听器
 * <p>
 * 在事务成功提交后执行自动审批，保证审批逻辑能读取到已落表的数据。
 * </p>
 *
 * @author claude
 */
@Slf4j
@Component
public class AutoApproveEventListener {

    @Resource
    private CaseApplyRecordService caseApplyRecordService;

    /**
     * 提交自动审批
     *
     * @param event event
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAutoApprove(AutoApproveEvent event) {
        String applyNo = event.getApplyNo();
        try {
            log.debug("事务提交后执行自动审批, applyNo:{}, applyCategory:{}", applyNo, event.getApplyCategory());
            caseApplyRecordService.tryAutoApprove(applyNo, event.getApplyCategory(), event.getUserModel());
        } catch (Exception e) {
            log.warn("自动审批失败, applyNo:{}", applyNo, e);
        }
    }
}
