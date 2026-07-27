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
@ApiModel(value = "QualityIllegalItemResp", description = "违规项响应实体")
public class QualityIllegalItemResp {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("违规项代码")
    private String illegalItemCode;

    @ApiModelProperty("违规项名称")
    private String illegalItemName;

    @ApiModelProperty("业务场景")
    private String bizSceneCode;

    @ApiModelProperty("业务场景路径名称")
    private String bizSceneNamePath;

    @ApiModelProperty("违规分类编码")
    private String classifyCode;

    @ApiModelProperty("违规分类名称")
    private String classifyName;

    @ApiModelProperty("违规等级")
    private Integer illegalLevel;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("删除标识  0：删除    1：未删除")
    private String delFlag;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("启用状态")
    private Integer enabledStatus;

    @ApiModelProperty("业务线")
    private String tenant;
}
