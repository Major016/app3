package cn.caijiajia.collectionmeasure.infrastructure.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户+租户 对
 * @author wukaiho
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserTenantPair {
    private String userName;
    private String tenantCode;
}
