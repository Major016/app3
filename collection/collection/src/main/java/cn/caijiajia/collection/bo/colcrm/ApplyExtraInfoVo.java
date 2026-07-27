package cn.caijiajia.collection.bo.colcrm;

import cn.caijiajia.collection.common.serialzer.*;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApplyExtraInfoVo {

    private String education; // 学历
    private String marriage; // 婚姻
    @JSONField(serializeUsing = NewEmailSerializer.class)
    private String email; // 邮箱
    @JSONField(serializeUsing = CompanyNameSerializer.class)
    private String companyName; // 公司名称
    private String city; // 所在城市
    private String firstContact; // 第一联系人
    @JSONField(serializeUsing = NewMobileLastSerializer.class)
    private String firstMobile; // 第一联系人手机号
    private String secondContact; // 第二联系人
    @JSONField(serializeUsing = NewMobileLastSerializer.class)
    private String secondMobile; // 第二联系人手机号
    private String graduationYear; // 毕业年份
}
