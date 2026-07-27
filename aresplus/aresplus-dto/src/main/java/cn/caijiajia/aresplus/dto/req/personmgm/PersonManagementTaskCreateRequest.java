package cn.caijiajia.aresplus.dto.req.personmgm;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/5/17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonManagementTaskCreateRequest {
    @ApiModelProperty("规则配置表id")
    @NotNull(message = "ruleConfigId is null")
    private Long ruleConfigId;

    @ApiModelProperty("任务生效时间")
    private Date effectiveTime;

    @ApiModelProperty("申请理由")
    @NotBlank(message = "applyReason is null")
    private String applyReason;

    @ApiModelProperty("主办人")
    private List<Long> primaryUsers;

    @ApiModelProperty("递补人")
    private Long replaceUser;

    @ApiModelProperty("规则配置明细")
    private List<Map<String,Object>> ItemDetails;

    @ApiModelProperty("附件信息")
    private PersonManagementTaskAttachReq attach;
}
