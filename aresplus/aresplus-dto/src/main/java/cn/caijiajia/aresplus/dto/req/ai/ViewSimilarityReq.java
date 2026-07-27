package cn.caijiajia.aresplus.dto.req.ai;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * ai查询相似度
 */
@Data
public class ViewSimilarityReq {

    @ApiModelProperty(value = "用户id")
    private String uid;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "图片base64编码")
    private String base64Code;

    @ApiModelProperty(value = "上传图片id")
    private String uploadId;

    @ApiModelProperty(value = "场景：停催申请，停催审批，减免申请，减免审批，工作台查看，工单处理")
    @NotNull
    private String scene;

    @ApiModelProperty(value = "图片类型")
    private String imageType;

    @ApiModelProperty(value = "操作人id")
    private Long operateId;


}
