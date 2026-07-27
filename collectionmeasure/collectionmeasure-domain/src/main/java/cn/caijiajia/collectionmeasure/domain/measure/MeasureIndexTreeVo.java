package cn.caijiajia.collectionmeasure.domain.measure;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeasureIndexTreeVo implements Comparable<MeasureIndexTreeVo>{

    @ApiModelProperty("主键")
    private long id;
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
    @ApiModelProperty("下级子指标集合")
    private List<MeasureIndexTreeVo> subChildren = new ArrayList();

    @ApiModelProperty("加工方式")
    private String processType;

    @ApiModelProperty("公式表达式")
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

    @ApiModelProperty("日期范围，TODAY:当天；UNTILDAY:本月至当天；LASTMONTH:上个月")
    private String dateRange;

    @ApiModelProperty("绩效标识：常量spTag")
    private String specialTag;

    @ApiModelProperty("分组：常量gp")
    private String grouping;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;


    /**
     * 指标代码相等则为一个实例对象
     * @param that
     * @return
     */
    @Override
    public int compareTo(MeasureIndexTreeVo that) {
        return Objects.equals(indexCode, that.indexCode) ? 1 : 0;
    }

}