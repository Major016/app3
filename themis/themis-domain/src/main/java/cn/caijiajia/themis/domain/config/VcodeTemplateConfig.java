package cn.caijiajia.themis.domain.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The type Sms send config.
 *
 * @Author qiumingli
 * @Description
 * @Date 2024 /8/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VcodeTemplateConfig {
    /**
     * smsCode
     */
    private String smsCode = "SMS_DEFAULT_8848";
    /**
     * signatures
     */
    private String signatures = "huanbei_prod";
    /**
     * 短信模板code
     */
    private Integer templateCode = 101;

    /**
     * 场景
     */
    private String medCenter = "wytj";
}
