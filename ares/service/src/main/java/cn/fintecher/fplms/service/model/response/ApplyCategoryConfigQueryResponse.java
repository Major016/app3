package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 审批类型查询Response
 * @Date 2018/10/23
 */
@Data
public class ApplyCategoryConfigQueryResponse {

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(notes = "审批类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty(notes = "状态")
    private CommonState commonState;

    @ApiModelProperty("操作时间")
    private Date createTime;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

}
