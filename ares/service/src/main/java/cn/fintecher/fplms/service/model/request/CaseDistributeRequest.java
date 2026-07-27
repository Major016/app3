package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.DepartmentType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: qijigui
 * @Date: 2018-09-11 16:10
 * @Description:
 */
@Data
public class CaseDistributeRequest {

    @ApiModelProperty("案件Ids")
    private List<Long> caseIds;

    @ApiModelProperty("分配类型")
    private DepartmentType distributeType;

    @ApiModelProperty("催收天数(部门)")
    private Integer partCollectionDays;

}
