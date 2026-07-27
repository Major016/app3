package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AppealRequest", description = "发起申诉请求实体")
public class AppealRequest {

    @NotNull(message = "租户不能为空")
    @ApiModelProperty("租户，客服为kf,贷后为dh,电销为dx")
    private String tenant;

    @NotNull(message = "质检单号不能为空")
    @ApiModelProperty("质检单号")
    private String checklist_id;

    @NotNull(message = "员工工号不能为空")
    @ApiModelProperty("申诉发起人的员工工号")
    private String staff_source_id;

    @NotNull(message = "申诉类型不能为空")
    @ApiModelProperty("申诉类型,默认default")
    private String type_api_key;

    @NotNull(message = "申诉概要不能为空")
    @ApiModelProperty("申诉概要")
    @Size(max = 30, min = 1, message = "申诉概要需在1到30之间")
    private String appeal_topic;

    @ApiModelProperty("申诉详细描述")
    private String appeal_details;

    @ApiModelProperty("附带资料的url链接")
    private List<String> attachment_url;

}
