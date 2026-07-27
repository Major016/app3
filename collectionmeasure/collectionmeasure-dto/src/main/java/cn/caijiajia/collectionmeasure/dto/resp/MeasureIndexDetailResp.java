package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel(value = "MeasureIndexDetailResp", description = "指标详情查询响应实体")
public class MeasureIndexDetailResp {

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

    @ApiModelProperty("下级子指标名称，公式时为中文表达式")
    private String subIndexName;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("指标状态")
    private String status;

    @ApiModelProperty("加工方式/指标类型")
    private String processType;

    @ApiModelProperty("公式表达式")
    private String expression;

    @ApiModelProperty("排序方式，ASC:正序，DESC：倒序")
    private String rankType;

    @ApiModelProperty("队列名称,多个")
    private String queueName;

    @ApiModelProperty("职场城市")
    private String workplace;

    @ApiModelProperty("作业标签")
    private String jobLabel;

    @ApiModelProperty("对照表代码")
    private String comparisonCode;
    @ApiModelProperty("对照表名称")
    private String comparisonName;

    @ApiModelProperty("统计函数，AVG：平均数 SUM:累计")
    private String function;

    @ApiModelProperty("日期范围，TODAY-当天,CURRENT_UP_HALF_MONTH-本月~上半月,CURRENT_DOWN_HALF_MONTH-本月~下半月,UNTILDAY-本月至当天,LASTMONTH-上个月,LAST_UP_HALF_MONTH-上个月~上半月,LAST_DOWN_HALF_MONTH-上个月~上半月")
    private String dateRange;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("绩效标识：常量spTag")
    private String specialTag;

    @ApiModelProperty("分组：常量gp")
    private String grouping;

    @ApiModelProperty("业务线")
    private String tenantCode;

    @ApiModelProperty("业务线描述")
    private String tenantCodeDesc;

}
