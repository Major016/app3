package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel(value = "MeasureIndexInfoResp", description = "指标信息查询响应实体")
public class MeasureIndexInfoResp {


    private Long id;

    @ApiModelProperty("指标来源")
    private String indexSource;

    @ApiModelProperty("使用场景")
    private String scene;

    @ApiModelProperty("指标类型")
    private String indexType;

    @ApiModelProperty("指标名称")
    private String indexName;

    @ApiModelProperty("指标代码")
    private String indexCode;

    @ApiModelProperty("指标层级")
    private Integer level;

    @ApiModelProperty("下级子指标")
    private String subIndexCodes;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("指标状态")
    private String status;

    @ApiModelProperty("操作人")
    private String operator;

    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date operateTime;

    @ApiModelProperty("加工方式")
    private String processType;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("业务线")
    private String tenantCode;

    @ApiModelProperty("业务线描述")
    private String tenantCodeDesc;

}
