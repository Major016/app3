package cn.caijiajia.themis.consumer.approval;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * The type Approval result handler factory.
 *
 * @author liuxiang2640
 * @date 2023 /11/10 description: 审批消息处理器工厂
 */
@Component
public class ApprovalResultHandlerFactory implements ApplicationContextAware {

    private ApplicationContext applicationContext;


    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext=applicationContext;
    }

    /**
     * Get instance approval result handler.
     *
     * @param approvalType the approval type
     * @return the approval result handler
     */
    public ApprovalResultHandler getInstance(String approvalType){
        String beanName = ApprovalTypeHandlerEnum.getByName(approvalType).getBeanName();
        return (ApprovalResultHandler)applicationContext.getBean(beanName);
    }
}