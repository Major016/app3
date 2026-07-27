package cn.caijiajia.collection.bo;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 *
 * @author changyong
 * @date 2019/9/6 | 2:05 PM
 *
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerExceedInfo {
    private String uid;
    private BigDecimal leftAmount;
    private Date longestExceedDate;
    private Date minCreatedDate;
    private Date minRepaymentDate;
    private Integer maxMDate;// M1-1，M2-2 M后边的数字
    private Integer totalStage; //总期数
    private Integer overdueStage;//逾期期数

    private List<OrdersInfo> ordersInfoList;//订单

}