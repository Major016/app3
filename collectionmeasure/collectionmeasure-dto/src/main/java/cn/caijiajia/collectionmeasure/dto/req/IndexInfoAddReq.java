package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel(value = "IndexInfoChooseReq", description = "指标信息选择请求")
public class IndexInfoAddReq {
    private static final long serialVersionUID = 38257423466924126L;

    @ApiModelProperty(name = "指标来源", required=true)
    @NotBlank(message = "指标来源不能为空")
    private String indexSource;

    @ApiModelProperty(name = "使用场景", required=true)
    @NotBlank(message = "使用场景不能为空")
    private String scene;

    @ApiModelProperty(name = "指标名称", required=true)
    @NotBlank(message = "指标名称不能为空")
    @Length(max = 50, message = "指标名称不能大于50个字节")
    private String indexName;

    @ApiModelProperty(name = "指标代码", required=true)
    @NotBlank(message = "指标代码不能为空")
    @Length(max = 30, message = "指标代码不能大于30个字节")
    private String indexCode;

    @ApiModelProperty("备注")
    @Length(max = 500, message = "备注不能大于500个字节")
    private String remark;

    @ApiModelProperty("指标状态")
    private String status = "ENABLE";

    @ApiModelProperty("加工方式")
    private String processType = "SYSTEM";

    @ApiModelProperty("公式表达式,格式：2*'指标代码1'/'指标代码2'+5")
    @Length(max = 500, message = "公式表达式不能大于500个字节")
    private String expression;

    @ApiModelProperty("排序方式，ASC:正序，DESC：倒序")
    private String rankType;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty("职场城市")
    private String workplace;

    @ApiModelProperty("作业标签")
    private String jobLabel;

    @ApiModelProperty("对照表代码")
    private String comparisonCode;

    @ApiModelProperty("统计函数，AVG：平均数 SUM:累计")
    private String function;

    @ApiModelProperty("日期范围，TODAY-当天,CURRENT_UP_HALF_MONTH-本月~上半月,CURRENT_DOWN_HALF_MONTH-本月~下半月,UNTILDAY-本月至当天,LASTMONTH-上个月,LAST_UP_HALF_MONTH-上个月~上半月,LAST_DOWN_HALF_MONTH-上个月~上半月")
    private String dateRange;

    @ApiModelProperty("指标类型NUMBER：数值 TEXT：文本 DATE:日期")
    private String indexType;

    @ApiModelProperty("绩效标识：常量spTag")
    private String specialTag;

    @ApiModelProperty("分组：常量gp")
    private String grouping;

    @ApiModelProperty("业务线")
    @NotBlank(message = "业务线不能为空")
    private String tenantCode;

}
