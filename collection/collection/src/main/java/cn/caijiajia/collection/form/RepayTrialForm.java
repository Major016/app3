package cn.caijiajia.collection.form;

import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;

/**
 * Created by xuhualong on 2017/2/22.
 */
public class RepayTrialForm {

    private String orderNo;
    private boolean exceedOnly;
    private String customerNo;

    private String stage;

    private String trialDate;


    private String userName;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public boolean isExceedOnly() {
        return exceedOnly;
    }

    public void setExceedOnly(boolean exceedOnly) {
        this.exceedOnly = exceedOnly;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getTrialDate() {
        return trialDate;
    }

    public void setTrialDate(String trialDate) {
        this.trialDate = trialDate;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void validate() {


        StringBuilder sb = new StringBuilder();
        if (StringUtils.isEmpty(this.customerNo)) {
            sb.append("客户号不能为空;");
        }
        if (StringUtils.isEmpty(customerNo) && StringUtils.isEmpty(orderNo)) {
            sb.append("客户号订单号不能全为空;");
        }

        if (StringUtils.isEmpty(this.userName)) {
            sb.append("操作用户不能为空;");
        }
        if (StringUtils.isNotEmpty(sb.toString())) {
            throw new CjjClientException(ErrorResponseConstants.COMMON_VALIDATE_ERROR_CODE, sb.toString());
        }
    }
}
