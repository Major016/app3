package cn.caijiajia.collectionchannel.dto.req.log;

import cn.caijiajia.collectionchannel.dto.req.PageBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 登陆日志
 *
 * @author shijianpeng
 */
@ApiModel("登陆日志请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class LoginLogPageReq extends PageBaseReq {
    private static final long serialVersionUID = -69044717443875698L;
    @ApiModelProperty("uid")
    @NotBlank
    private String uid;
    @ApiModelProperty("userName")
    @NotBlank
    private String userName;
    @ApiModelProperty("clientIp")
    private String clientIp;
}
