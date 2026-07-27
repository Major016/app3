package cn.caijiajia.collectionchannel.dto.req.pressingkey;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * The type Pressing key by day req.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/28
 */
@ApiModel("施压点每日汇总请求")
@Data
public class PressingKeyByDayReq {
    @ApiModelProperty("查看模式")
    @NotBlank
    private String type;

    @ApiModelProperty("uid")
    @NotBlank
    private String uid;

    @ApiModelProperty("年")
    @NotBlank
    private String session_year;

    @ApiModelProperty("月")
    @NotBlank
    private String session_month;

    @ApiModelProperty("施压点工具")
    private String pressing_tool;
}
