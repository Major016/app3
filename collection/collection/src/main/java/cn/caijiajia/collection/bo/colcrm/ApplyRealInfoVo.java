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
public class ApplyRealInfoVo {

    private String productName; // 产品名称
    private String name; // 姓名
    @JSONField(serializeUsing = NewMobileLastSerializer.class)
    private String mobile; // 手机号
    @JSONField(serializeUsing = NewIdCardSerializer.class)
    private String identificationNo; // 身份证号码
    private String issueGroup; // 发证机关
    @JSONField(serializeUsing = NewAddressSerializer.class)
    private String identificationAddress; // 证件地址
    private String gender; // 性别
    private String ethnic; // 民族
    private String validBetween; // 有效期
}
