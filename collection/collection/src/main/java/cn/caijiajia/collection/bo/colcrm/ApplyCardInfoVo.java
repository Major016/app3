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
public class ApplyCardInfoVo {

    @JSONField(serializeUsing = BankCardSerializer.class)
    private String cardNo; // 卡号
    private String cardType; // 卡类型
    private String repayDay; // 还款日
    private String creditLimit; // 信用额度
}
