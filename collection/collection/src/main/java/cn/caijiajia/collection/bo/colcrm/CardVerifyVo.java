package cn.caijiajia.collection.bo.colcrm;

import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import cn.caijiajia.collection.common.serialzer.MobileSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardVerifyVo {

    @JSONField(serializeUsing = MobileLastSerializer.class)
    private String mobile; // 签约手机号
    @JSONField(serializeUsing = BankCardSerializer.class)
    private String cardNo; // 银行卡号
    private String bankName; // 银行名称
    private String status; // 卡片验证结果
    private String speech; // 显示话术
    private String verificationChannel; // 验卡渠道
    private Long verificationTime; // 验证时间
    private String cardType; // 卡类型
}
