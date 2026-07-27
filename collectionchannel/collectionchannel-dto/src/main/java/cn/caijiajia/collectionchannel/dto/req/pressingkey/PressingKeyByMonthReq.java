package cn.caijiajia.collectionchannel.dto.req.pressingkey;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * The type Pressing key by month req.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/28
 */
@ApiModel("施压点月度汇总请求")
@Data
public class PressingKeyByMonthReq {
    @ApiModelProperty("查看模式")
    @NotBlank
    private String type;

    @ApiModelProperty("uid")
    @NotBlank
    private String uid;
}
