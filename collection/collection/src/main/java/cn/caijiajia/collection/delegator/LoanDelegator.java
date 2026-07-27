package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.bo.CustomerInfo;
import cn.caijiajia.collection.dto.RepaymentTrialForm;
import cn.caijiajia.collection.dto.StagePlanResp;
import cn.caijiajia.collection.form.RepayTrialForm;
import cn.caijiajia.collection.form.resp.RepayTrialResp;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class LoanDelegator {

    @Autowired
    LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;

    @Autowired
    LoanOrderFeignClientProxy loanOrderFeignClientProxy;

    @Autowired
    LoanFeignClientProxy loanFeignClientProxy;

    public RepayTrialResp repayTrail(RepayTrialForm repayTrialForm) {
        RepaymentTrialForm repaymentTrialForm = RepaymentTrialForm.builder()
                .orderNo(repayTrialForm.getOrderNo())
                .customerNo(repayTrialForm.getCustomerNo())
                .calStage(Integer.valueOf(repayTrialForm.getStage()))
                .trialDate(repayTrialForm.getTrialDate())
                .exceedStatus(String.valueOf(repayTrialForm.isExceedOnly()))
                .calType("REPAY")
                .build();


        CustomerInfo customerInfo = null;
        try {
            customerInfo = this.repaymentTrial(repaymentTrialForm);
        } catch (Exception e) {
            log.error("loanDelegator.repaymentTrial error", e);
        }

        if (customerInfo == null) {
            RepayTrialResp repayTrialResp = new RepayTrialResp();
            repayTrialResp.setSuccess(false);
            repayTrialResp.setMsg("系统异常");
            return repayTrialResp;
        } else {
            RepayTrialResp repayTrialResp = new RepayTrialResp();
            repayTrialResp.setSuccess(true);
            repayTrialResp.setAmount(customerInfo.getLeftAmount());
            repayTrialResp.setFee(customerInfo.getLeftFee());
            repayTrialResp.setPrincipal(customerInfo.getLeftPrincipal());
            repayTrialResp.setLateFee(customerInfo.getLeftLateFee());
            return repayTrialResp;
        }
    }

    public CustomerResp getCustomerByUid(String uid) {
        return loanCustomerFeignClientProxy.getCustomerByUid(uid);
    }

    public CustomerResp getByCustomerNo(String customerNo) {
        return loanCustomerFeignClientProxy.get(customerNo);
    }

    public CustomerInfo repaymentTrial(RepaymentTrialForm form) {
        return null;
    }

    public List<StagePlanResp> getStagePlanByUid(String uid) {
        return (List<StagePlanResp>) loanOrderFeignClientProxy.getStagePlanByUid(uid);
    }

    public StageOrdersResp getOrdersInfo(String uid,
                                         Boolean includePlan,
                                         List<String> statuses,
                                         List<String> businessTypes,
                                         List<String> orderNo) {
        return loanFeignClientProxy.getOrdersInfo(uid, businessTypes, orderNo, statuses, includePlan, null);
    }


}
