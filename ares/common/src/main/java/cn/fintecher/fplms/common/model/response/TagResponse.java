package cn.fintecher.fplms.common.model.response;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 客户标签返回对象
 * @Date: 5:51 下午 2020/11/19
 */

@Data
public class TagResponse {
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "代码编号")
    private String code;

    @ApiModelProperty(value = "状态")
    private TagStatus tagStatus;

    @ApiModelProperty(value = "优先级")
    private Integer priority;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "所属组别")
    private SystemGroup systemGroup;

    @ApiModelProperty(value = "标签性质")
    private CommonFlag property;

    @ApiModelProperty(value = "所属层级")
    private TagLevel tagLevel;

    @ApiModelProperty(value = "是否可维护")
    private CommonFlag isMaintain;

    @ApiModelProperty(value = "过期日类型")
    private ExpireType expireType;

    @ApiModelProperty(value = "过期日期")
    private Date expirationDate;

    @ApiModelProperty(value = "过期自然月")
    private Integer expirationMonth;
}
