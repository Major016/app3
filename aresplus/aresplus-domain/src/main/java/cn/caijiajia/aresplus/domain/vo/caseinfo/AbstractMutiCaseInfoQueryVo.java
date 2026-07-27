package cn.caijiajia.aresplus.domain.vo.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 多案件查询抽象类
 */
@Data
public abstract class AbstractMutiCaseInfoQueryVo extends BaseCaseInfoQueryVo {

    @ApiModelProperty(value = "主催收员姓名")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "协催收员姓名")
    private String assistCollectorRealName;

    @ApiModelProperty(value = "协催案件过期开始时间")
    private Date assistCaseExpireDateStart;

    @ApiModelProperty(value = "协催案件过期结束时间")
    private Date assistCaseExpireDateEnd;

    @ApiModelProperty(value = "主催案件过期开始时间")
    private Date caseExpireDateStart;

    @ApiModelProperty(value = "主催案件过期开始时间")
    private Date caseExpireDateEnd;

    @ApiModelProperty(value = "开始条数")
    private Long startIndex;

    @ApiModelProperty(value = "结束条数")
    private Long endIndex;
}
