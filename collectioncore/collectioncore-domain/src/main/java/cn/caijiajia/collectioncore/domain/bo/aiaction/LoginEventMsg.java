package cn.caijiajia.collectioncore.domain.bo.aiaction;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录事件消息
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginEventMsg {

    /**
     * 请求方
     */
    private String requester;

    /**
     * 业务流业务类型
     */
    private String bizFlowBusinessType;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 操作系统
     */
    private String os;

    /**
     * 事件追踪ID
     */
    @JSONField(name = "_EVENT_TRACK_ID")
    private String eventTrackId;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 业务流业务值
     */
    private String bizFlowBusinessValue;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 财加家ID
     */
    private String cjjid;

    /**
     * 请求渠道
     */
    private String requestChannel;

    /**
     * iv
     */
    private Long iv;
}
