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
@ApiModel(value = "QualitySelfParamDefineResp", description = "自定义参数定义响应实体")
public class QualitySelfParamDefineResp {

    private Long id;

    @ApiModelProperty("参数代码")
    private String selfParamCode;

    @ApiModelProperty("参数名称")
    private String selfParamName;

    @ApiModelProperty("参数类型")
    private String selfParamType;

    @ApiModelProperty("参数类型")
    private String selfParamTypeName;

    @ApiModelProperty("启用状态")
    private Integer enabledStatus;

    @ApiModelProperty("参数值集")
    private String selfParamValues;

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
}
