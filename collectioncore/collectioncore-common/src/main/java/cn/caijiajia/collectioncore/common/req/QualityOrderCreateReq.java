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

/**
 * @description: 业务场景授权关联请求
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-28 14:57
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualityOrderCreateReq", description = "质检计划创建质检单请求实体")
public class QualityOrderCreateReq {

    @ApiModelProperty(value = "经营计划流水号",required = true)
    @NotBlank(message = "bizSerial不能为空")
    private String bizSerial;

    @ApiModelProperty(value = "创建质检单动作流水号",required = true)
    @NotBlank(message = "actionSerial不能为空")
    private String actionSerial;

    @ApiModelProperty(value = "循环智能等外部系统接入的流水号")
    private String externalBizSerial;

    @NotBlank(message = "taskId不能为空")
    @ApiModelProperty(value = "经营计划引擎活动id",required = true)
    private String taskId;

    @NotBlank(message = "liableStaffId不能为空")
    @ApiModelProperty("责任人Id")
    private String liableStaffId;

    @NotBlank(message = "qualityItemCode不能为空")
    @ApiModelProperty("质检项编码")
    private String qualityItemCode;

    @ApiModelProperty(value = "违规项代码列表",required = true)
    @NotNull(message = "违规项不能为空")
    private List<String> illegalItems;

    @ApiModelProperty("关联页面主键输入值")
    private String unionPagePkValue;

    @ApiModelProperty("备注内容")
    private String remark;

    @ApiModelProperty("自定义参数的键值对JSON字符串")
    private String selfParamData;

    @ApiModelProperty("创建人")
    private String createdBy;
}
