package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: changyong
 * @Date: 2018/8/16 17:57
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentInfoResultBo {

     private String result; //还款成功",
     private String principle; //1.23",
     private String deductType; //主动还款",
     private String thirdPartyResult; //交易成功",
     private String updatedAt; //2018-08-23 19:19:44"
     private String createdAt; //2018-08-23 19:19:44"
     private String ordNo; // 订单号
     private String stgPlnNo; // 分期计划号
}
