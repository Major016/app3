package cn.caijiajia.aresplus.dto.req.med;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 调解案件调解结果修改
 * @author qml
 */
@Data
public class MedCaseUpdateStatusReq implements Serializable {
    private static final long serialVersionUID = 4612850187458645070L;

    @ApiModelProperty("调解号集合")
    @NotEmpty(message = "调解号集合不能为空")
    private List<String> medNos;

    @ApiModelProperty("审批结果")
    private String applyResult;

    @ApiModelProperty("结案状态")
    @NotEmpty(message = "结案状态不能为空")
    private String caseStatus;

    @ApiModelProperty("调解结果")
    private String medStatus;

    @ApiModelProperty("操作人名称")
    @NotEmpty(message = "操作人名称不能为空")
    private String operatorRealName;

    @ApiModelProperty("操作人ID")
    @NotNull(message = "操作人ID不能为空")
    private Long operatorId;
}
