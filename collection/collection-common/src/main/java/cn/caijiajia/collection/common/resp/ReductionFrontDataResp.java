package cn.caijiajia.collection.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 减免前置数据响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionFrontDataResp", description = "减免前置数据响应")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReductionFrontDataResp implements Serializable {
    private static final long serialVersionUID = -8653172014998567015L;
    @ApiModelProperty(value = "经办信息")
    private User user;
    @ApiModelProperty(value = "客户信息")
    private Customer customer;

    @ApiModel(value = "User", description = "经办信息")
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class User {
        @ApiModelProperty(value = "规则码")
        private String ruleCode;
        @ApiModelProperty(value = "可减免客户数量")
        private Integer canAdjustNum;
        @ApiModelProperty(value = "可减免金额额度(单位：分)")
        private Integer canAdjustAmount;

        /**
         * 默认值
         *
         * @return User
         */
        public static User defaultUser() {
            User user = new User();
            user.setCanAdjustNum(0);
            user.setCanAdjustAmount(0);
            return user;
        }
    }

    @ApiModel(value = "Customer", description = "客户信息")
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Customer {
        @ApiModelProperty(value = "减免推荐系数")
        private String recommendationFactor;
        @ApiModelProperty(value = "逾期计划，客户维度最高可减免金额(单位：分)")
        private Integer overduePlanMaxAmount;
        @ApiModelProperty(value = "逾期及最近一期M0，客户维度最高可减免金额(单位：分)")
        private Integer currentPlanMaxAmount;
        @ApiModelProperty(value = "全部计划，客户维度最高可减免金额(单位：分)")
        private Integer allPlanMaxAmount;
        @ApiModelProperty(value = "本次是否可进行逾期计划调整或逾期及最近一期M0调整")
        private Boolean canCurrentPlanAdjust;
        @ApiModelProperty(value = "本次是否可进行全部计划调整")
        private Boolean canAllPlanAdjust;

        /**
         * 默认值
         *
         * @return Customer
         */
        public static Customer defaultCustomer() {
            Customer customer = new Customer();
            customer.setRecommendationFactor("0");
            customer.setOverduePlanMaxAmount(0);
            customer.setCurrentPlanMaxAmount(0);
            customer.setAllPlanMaxAmount(0);
            customer.setCanCurrentPlanAdjust(Boolean.FALSE);
            customer.setCanAllPlanAdjust(Boolean.FALSE);
            return customer;
        }
    }

}


