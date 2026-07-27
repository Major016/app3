package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: xiaqun
 * @Description: 标签模型
 * @Date: 3:24 下午 2020/11/21
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TagModel {
    @ApiModelProperty(value = "标签ID")
    private Long tagId;

    @ApiModelProperty(value = "标签名称")
    private String tagName;
}
