package cn.caijiajia.collectioncore.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author wdy
 * @date 2022-02-22
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualityOrderInfoQueryResp", description = "质检单列表查询响应实体")
public class QualityOrderInfoQueryResp implements Serializable {

    private static final long serialVersionUID = 6109308961108883758L;

    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("业务场景编码")
    private String bizSceneCode;
    @ApiModelProperty("业务场景名称")
    private String bizSceneNamePath;
    @ApiModelProperty("质检单号")
    private String qualityOrderNo;
    @ApiModelProperty("责任人姓名")
    private String liableStaffName;
    @ApiModelProperty("bpm单号")
    private String bpmOrderNo;
    @ApiModelProperty("bpm单处理状态")
    private String qualityOrderStatus;
    @ApiModelProperty("是否违规")
    private String bpmIllegalResult;
    @ApiModelProperty("创建人")
    private String createdBy;
    @ApiModelProperty("修改人")
    private String updatedBy;
    @ApiModelProperty("当前处理人")
    private String bpmStaffNames;
    @ApiModelProperty("当前处理人id")
    private String bpmStaffIds;
    @ApiModelProperty("质检项")
    private String qualityItemCode;
    @ApiModelProperty("质检项名称")
    private String qualityItemName;
    @ApiModelProperty("违规项")
    private String illegalItemName;
    @ApiModelProperty("违规分类")
    private String classifyName;
    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty("修改时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
