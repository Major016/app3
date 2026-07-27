package cn.caijiajia.collection.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 查询用户名字
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloudMobileQueryUserNameReq {

    private String cloudAccount;

    private Date sessionTime;
}
