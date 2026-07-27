package cn.fintecher.fplms.service.model.event;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.model.UserModel;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 自动审批事件
 * <p>
 * 在事务内发布，由 {@link org.springframework.transaction.event.TransactionalEventListener} 监听，
 * 确保事务提交后才执行自动审批，避免审批逻辑读取到未提交的数据。
 * </p>
 *
 * @author claude
 */
@Getter
public class AutoApproveEvent extends ApplicationEvent {

    /**
     * 申请编号
     */
    private final String applyNo;

    /**
     * 申请类别
     */
    private final ApplyCategory applyCategory;

    /**
     * 当前操作用户
     */
    private final UserModel userModel;

    public AutoApproveEvent(Object source, String applyNo, ApplyCategory applyCategory, UserModel userModel) {
        super(source);
        this.applyNo = applyNo;
        this.applyCategory = applyCategory;
        this.userModel = userModel;
    }
}
