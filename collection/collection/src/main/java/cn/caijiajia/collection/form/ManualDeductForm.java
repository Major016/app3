package cn.caijiajia.collection.form;

import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;

/**
 * Created by xuhualong on 2017/2/22.
 */
public class ManualDeductForm {
    /**
     * 金额
     */
    private Integer amount;
    /**
     * 客户号
     */
    private String customerNo;
    /**
     * 用户名
     */
    private String userName;

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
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
        if (null == this.amount || this.amount < 0) {
            sb.append("扣款金额错误;");
        }

        if (StringUtils.isEmpty(this.userName)) {
            sb.append("操作用户不能为空;");
        }
        if (StringUtils.isNotEmpty(sb.toString())) {
            throw new CjjClientException(ErrorResponseConstants.COMMON_VALIDATE_ERROR_CODE, sb.toString());
        }
    }
}
