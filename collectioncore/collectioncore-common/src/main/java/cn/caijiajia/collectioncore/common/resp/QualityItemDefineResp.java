package cn.caijiajia.collectioncore.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualityItemDefineResp", description = "质检项定义响应实体")
public class QualityItemDefineResp {

    private Long id;

    @ApiModelProperty("质检项代码")
    private String qualityItemCode;

    @ApiModelProperty("质检项名称")
    private String qualityItemName;

    @ApiModelProperty("业务场景")
    private String bizSceneCode;
    @ApiModelProperty("业务场景路径名称")
    private String bizSceneNamePath;

    @ApiModelProperty("流程Key")
    private String bpmProcessKey;
    @ApiModelProperty("流程Key的名称")
    private String bpmProcessKeyName;

    @ApiModelProperty("关联页面编码")
    private String unionPageCode;

    @ApiModelProperty("启用状态")
    private Integer enabledStatus;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("业务线")
    private String tenant;
}
