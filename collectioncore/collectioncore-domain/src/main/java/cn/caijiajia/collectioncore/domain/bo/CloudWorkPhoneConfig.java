package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 云手机相关配置项
 * @author liuxiang2640
 * @date 2024/11/20
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloudWorkPhoneConfig {

    /**
     * 奥创工作手机租户id
     */
    private String workPhoneTenantId;
    /**
     * 奥创云手机租户id
     */
    private String workPhoneCloudTenantId;

}
