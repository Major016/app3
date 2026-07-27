package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 减免规则列表响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionRuleListResponse", description = "减免规则列表响应")
@Data
public class ReductionRuleListResponse implements Serializable {
    private static final long serialVersionUID = -3662138448572330088L;
    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "规则代码")
    private String code;
    @ApiModelProperty(value = "规则名称")
    private String name;
    @ApiModelProperty(value = "状态")
    private Integer status;
    @ApiModelProperty(value = "操作人")
    private String operatorRealName;
    @ApiModelProperty(value = "操作时间")
    @JSONField(format = DateUtils.YMDHMS2)
    private Date updatedAt;
}
