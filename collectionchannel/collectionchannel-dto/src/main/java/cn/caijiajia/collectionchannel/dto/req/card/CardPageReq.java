package cn.caijiajia.collectionchannel.dto.req.card;

import cn.caijiajia.collectionchannel.dto.req.PageBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 银行卡分页
 *
 * @author shijianpeng
 */
@ApiModel("银行卡分页请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class CardPageReq extends PageBaseReq {
    private static final long serialVersionUID = -2551020346781276558L;
    @ApiModelProperty("uid")
    @NotBlank
    private String uid;
}
