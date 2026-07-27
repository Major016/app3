package cn.caijiajia.collectionchannel.dto.req.deduct;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 扣款查询请求
 *
 * @author shijanpeng
 */
@ApiModel("扣款查询请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductResultReq extends BaseReq {
    private static final long serialVersionUID = -6365330006936238918L;
    @ApiModelProperty(value = "扣款流水号")
    private String deductNo;
}
