package cn.caijiajia.collection.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * ReductionUserDataVO
 *
 * @author shijianpeng
 */
@Data
public class ReductionUserDataVO implements Serializable {
    private static final long serialVersionUID = -8890428489289095857L;
    @ApiModelProperty("字段名")
    private String key;
    @ApiModelProperty("字段值")
    private String value;
}