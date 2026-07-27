package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 下拉框元素回显
 */
@Data
public class SelectElementResp {

    @ApiModelProperty("展示名称")
    private String name;

    @ApiModelProperty("真实数据")
    private String value;
}
