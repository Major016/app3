package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wdy
 * @date 2022-02-23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityOrderInfoSaveReq", description = "质检单新增和编辑请求")
public class QualityOrderInfoSaveReq{

    @ApiModelProperty("业务场景编码")
    private String bizSceneCode;

    @ApiModelProperty("质检项编码")
    private String qualityItemCode;

    @ApiModelProperty(value = "责任人Id")
    private String liableStaffId;

    @ApiModelProperty(value = "责任人")
    private String liableStaffName;

    @ApiModelProperty("关联系统页面编码")
    private String unionPageCode;

    @ApiModelProperty("关联主键")
    private String unionIdentity;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty(value = "违规项代码列表",required = true)
    @NotNull(message = "违规项不能为空")
    private List<String> illegalItems;

    @ApiModelProperty("自定义参数")
    private List<QualitySelfParamReq> paramReqList;
}
