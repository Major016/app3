package cn.caijiajia.aresplus.dto.req.med;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 描述: 调解案件列表查询参数
 * @author qml
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class HistoryMedCaseInfoReq extends PageRequest {
    private static final long serialVersionUID = 4612850187458645070L;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "租户Code")
    private String tenantCode;
}
