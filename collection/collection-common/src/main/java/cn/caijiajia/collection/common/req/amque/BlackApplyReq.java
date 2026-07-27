package cn.caijiajia.collection.common.req.amque;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "腾讯云黑名单请求体")
public class BlackApplyReq {

    @ApiModelProperty("操作类型，A为新增，D为删除")
    private String operationType;

    @ApiModelProperty("黑名单值，BlackType为01时，填写11位手机号码")
    private String blackValue;

    @ApiModelProperty("备注")
    private String blackDescription;

    @ApiModelProperty("黑名单生效截止日期，格式为YYYY-MM-DD，不填默认为永久")
    private String blackValidDate;

}
