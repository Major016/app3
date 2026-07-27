package cn.caijiajia.collectionchannel.dto.resp.caseInfo;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The type Case label info resp.
 *
 * @author shijianpeng
 */
@ApiModel("案件标签响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class CaseLabelInfoResp extends BaseResp {
    private static final long serialVersionUID = -185930368293054163L;
    @ApiModelProperty("标签值")
    private  String value;
}
