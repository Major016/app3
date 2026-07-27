package cn.caijiajia.themis.domain.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * The type Transfer subject config.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/7
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferSubjectConfig {
    /**
     * 公司名称
     */
    private String name;
    /**
     * 公司地址
     */
    private String address;
    /**
     * 联系人姓名
     */
    private String contactName;
    /**
     * 联系人电话
     */
    private String contactPhone;
    /**
     * 公司社会统一信用代码
     */
    private String code;
    /**
     * 公司法定代表人
     */
    private String legal;
    /**
     * 描述
     */
    private String desc;
    /**
     * 是否支持担保
     */
    private Boolean supportGua;
    /**
     * 短信配置
     */
    private List<SmsTemplateConfig> sms;
}
