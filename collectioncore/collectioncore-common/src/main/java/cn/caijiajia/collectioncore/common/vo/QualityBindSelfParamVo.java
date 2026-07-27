package cn.caijiajia.collectioncore.common.vo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityBindSelfParamVo {

    @ApiModelProperty("业务场景编码")
    private String bizSceneCode;
    @ApiModelProperty("质检项编码")
    private String qualityItemCode;

    @ApiModelProperty("自定义参数编码")
    private String selfParamCode;
    @ApiModelProperty("自定义参数名称")
    private String selfParamName;
    @ApiModelProperty("自定义参数类型")
    private String selfParamType;
    @ApiModelProperty("参数值集")
    private String selfParamValues;
    @ApiModelProperty("是否启用")
    private Boolean enabledStatus;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

}