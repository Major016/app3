package cn.caijiajia.collectionchannel.dto.req.person;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 客户信息
 *
 * @author shijianpeng
 */
@ApiModel("客户信息请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class PersonReq extends BaseReq {
    private static final long serialVersionUID = 5946721374182078436L;
    @ApiModelProperty("uid")
    @NotBlank
    private String uid;
}
