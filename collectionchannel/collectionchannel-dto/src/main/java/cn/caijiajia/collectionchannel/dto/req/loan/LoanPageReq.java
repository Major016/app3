package cn.caijiajia.collectionchannel.dto.req.loan;

import cn.caijiajia.collectionchannel.dto.req.PageBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 订单
 *
 * @author shijianpeng
 */
@ApiModel("订单请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class LoanPageReq extends PageBaseReq {
    private static final long serialVersionUID = 838642711021887046L;
    @ApiModelProperty("uid")
    @NotBlank
    private String uid;
}
