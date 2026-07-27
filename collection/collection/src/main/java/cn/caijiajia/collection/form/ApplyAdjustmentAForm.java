package cn.caijiajia.collection.form;

/**
 * Created by xuhualong on 2017/2/22.
 */

import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;

/**
 * 调费申请表单
 */
public class ApplyAdjustmentAForm {
    private Integer adjustFee;
    private Integer adjustInterest;
    private Integer adjustLateFee;
    private Integer adjustPrincipal;
    private String memo;
    private String userName;
    private String orderNo;

    public Integer getAdjustFee() {
        return adjustFee;
    }

    public void setAdjustFee(Integer adjustFee) {
        this.adjustFee = adjustFee;
    }

    public Integer getAdjustInterest() {
        return adjustInterest;
    }

    public void setAdjustInterest(Integer adjustInterest) {
        this.adjustInterest = adjustInterest;
    }

    public Integer getAdjustLateFee() {
        return adjustLateFee;
    }

    public void setAdjustLateFee(Integer adjustLateFee) {
        this.adjustLateFee = adjustLateFee;
    }

    public Integer getAdjustPrincipal() {
        return adjustPrincipal;
    }

    public void setAdjustPrincipal(Integer adjustPrincipal) {
        this.adjustPrincipal = adjustPrincipal;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public void validate() {


        StringBuilder sb = new StringBuilder();
        if (StringUtils.isEmpty(this.orderNo)) {
            sb.append("订单号不能为空;");
        }
        if (StringUtils.isEmpty(this.userName)) {
            sb.append("操作用户不能为空;");
        }
        if (StringUtils.isNotEmpty(sb.toString())) {
            throw new CjjClientException(ErrorResponseConstants.COMMON_VALIDATE_ERROR_CODE,sb.toString());
        }


    }
}
