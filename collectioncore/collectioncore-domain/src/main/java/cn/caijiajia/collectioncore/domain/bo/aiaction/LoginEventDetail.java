package cn.caijiajia.collectioncore.domain.bo.aiaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录事件详情
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginEventDetail {

    /**
     * 失败原因
     */
    private String failReason;


    /**
     * 登录时间
     */
    private String loginDateTime;


    /**
     * 登录渠道
     */
    private String loginChannel;


}
