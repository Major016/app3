package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @Description 实体信息
 * @Date 2020/11/23 17:02
 **/
@Data
public class EntityModel implements Serializable {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("实体ID")
    private String entityId;

    @ApiModelProperty("需要规避的催收员code")
    private Set<String> codes = new HashSet<>();

    @ApiModelProperty("实体下账户")
    private List<CaseSimpleModel> caseInfoList;

    @ApiModelProperty("分配金额")
    private BigDecimal entityOverdueAmount = BigDecimal.ZERO;

}
