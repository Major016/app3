package cn.caijiajia.collection.bo.colcrm;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnjoyPayAccountVo {
    private String accountStatus; // 开户状态
    private String bankName; // 开户行
    private String debitCardNo; // 二类户账号
    private String bankCardNo; // 开户银行卡
    private String affiliatedBank; // 开户卡所属银行
    private String cardType; // 开户卡类型
    private String failureReason; // 开户失败原因
    private Long createdAt; // 开户时间
}
