package cn.caijiajia.aresplus.dto.vo.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * CaseInfoRecordSimpleVO
 *
 * @author shijianpeng
 */
@Data
public class CaseInfoRecordSimpleVO implements Serializable {
    private static final long serialVersionUID = 9018692735712411789L;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty(notes = "催收方式")
    private String ruleCategory;
    @ApiModelProperty("协催人员ID")
    private Long assistCollectorId;
    @ApiModelProperty("普通催收员ID")
    private Long currentCollectorId;
}
