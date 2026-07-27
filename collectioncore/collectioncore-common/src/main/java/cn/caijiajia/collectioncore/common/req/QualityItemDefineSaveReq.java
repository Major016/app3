package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityItemDefineSaveReq", description = "质检项定义新增和编辑请求")
public class QualityItemDefineSaveReq {


    @ApiModelProperty(value = "质检项代码",required = true)
    @NotBlank(message = "质检项代码不能为空")
    private String qualityItemCode;

    @ApiModelProperty(value = "质检项名称",required = true)
    @NotBlank(message = "质检项名称不能为空")
    private String qualityItemName;

    @ApiModelProperty(value = "业务场景",required = true)
    @NotBlank(message = "业务场景不能为空")
    private String bizSceneCode;

    @ApiModelProperty(value = "Bpm流程KEY",required = true)
    @NotBlank(message = "Bpm流程KEY不能为空")
    private String bpmProcessKey;

    @ApiModelProperty("自定义参数代码列表")
    private List<String> selfParams;

    @ApiModelProperty(value = "启用状态",required = true)
    @NotNull(message = "启用状态不能为空")
    private Integer enabledStatus;

    @ApiModelProperty("关联系统页面编码")
    private String unionPageCode;
}
