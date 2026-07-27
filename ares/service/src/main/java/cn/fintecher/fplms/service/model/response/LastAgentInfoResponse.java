package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * The type Last agent info response.
 */
@Data
public class LastAgentInfoResponse {
    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "联系人表唯一主键")
    private long contId ;

    @ApiModelProperty(value = "场景号")
    private String businessCode;

    @ApiModelProperty(value = "坐席号")
    private String agentId;


}
