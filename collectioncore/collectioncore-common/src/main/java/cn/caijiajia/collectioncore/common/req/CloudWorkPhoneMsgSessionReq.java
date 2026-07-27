package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.Date;
import java.util.List;
/**
 * CloudWorkPhoneMsgSessionReq req
 * @author liuxiang2640
 * @date 2024/09/04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "CloudWorkPhoneMsgSessionReq",description = "工作手机云短信会话推送参数")
public class CloudWorkPhoneMsgSessionReq {

    private String uid;

    /**
     * @Description 客户手机号
     */
    private String mobile;


    /**
     * @Description 坐席id
     */
    private String staffId;


    /**
     * @Description 会话开始时间
     */
    private Date beginTime;


    /**
     * @Description 会话结束时间
     */
    private Date endTime;

    @ApiModelProperty("要分配的好友ID列表")
    @NotEmpty(message = "sessionDetails不能为空")
    @Valid
    private List<SessionDetail> sessionDetails;

    /**
     * WechatFriendIdsDTO
     */
    @NoArgsConstructor
    @Data
    public static class SessionDetail {
  /**
     * @Description 说话角色 S代表坐席，C代表客户
     */
     private String role;


    /**
     * @Description 发送时间
     */
     private Date sendTime;


    /**
     * @Description 内容类型:TEXT or IMAG
     */
     private String contentType;


    /**
     * @Description 内容
     */
     private String content;

    /**
     * @Description 外部资源id
     */
    private String externalId;
    }
}
