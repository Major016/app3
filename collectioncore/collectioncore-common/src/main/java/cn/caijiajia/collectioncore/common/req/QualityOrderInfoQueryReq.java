package cn.caijiajia.collectioncore.common.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author wdy
 * @date 2022-02-21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityOrderInfoQueryReq", description = "质检单查询请求")
public class QualityOrderInfoQueryReq{

    @ApiModelProperty(value = "质检单流水号")
    private String qualityOrderNo;

    @ApiModelProperty(value = "质检项")
    private List<String> qualityItemName;

    @ApiModelProperty(value = "业务场景")
    private List<String> bizSceneCode;

    @ApiModelProperty(value = "处理状态")
    private String qualityOrderStatus;

    @ApiModelProperty(value = "责任人")
    private String liableStaffName;

    @ApiModelProperty(value = "当前处理人")
    private List<String> bpmStaffNames;

    @ApiModelProperty("违规项")
    private List<String> illegalItemCode;

    @ApiModelProperty("违规分类-若为空则使用业务场景条件的所有分类")
    private List<String> classifyCodes;

    @ApiModelProperty("是否违规0否，1是")
    private String isIllegal;

    @ApiModelProperty(value = "页码",required = true)
    @NotNull(message = "pageNum not null")
    private Integer pageNum=1;

    @ApiModelProperty(value = "页面大小",required = true)
    @NotNull(message = "pageSize not null")
    private Integer pageSize=10;

    @ApiModelProperty(value = "查询开始时间")
    private Date from;

    @ApiModelProperty(value = "查询结束时间")
    private Date to;

    @ApiModelProperty(value = "是否掩码true.是、false是")
    private Boolean isMask;

    private Integer isQuery=0;

    @ApiModelProperty(value = "当前处理人")
    private String newBpmStaffNames;
}
