package cn.caijiajia.aresjob.model;


import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcMonthAllocatedRec;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description 分案模型
 * @Date 2020/12/4 15:46
 **/
@Data
public class AllotRunningModel implements Serializable {
    private static final long serialVersionUID = -1L;

    @ApiModelProperty("固值")
    private String fixedCount;

    @ApiModelProperty("分案系数")
    private BigDecimal proportion;

    @ApiModelProperty("已分配金额")
    private BigDecimal allocatedAmount = BigDecimal.ZERO;

    @ApiModelProperty("已分配数量")
    private Integer allocatedCount = 0;

    @ApiModelProperty("已分配经办Code")
    private String collectorCode;

    @ApiModelProperty("经办ID")
    private Long handleId;

    @ApiModelProperty("本月已分配案件数量")
    private Integer monthAllocateCount = 0;

    @ApiModelProperty("本月已分配案件总金额")
    private BigDecimal monthAllocateAmount = BigDecimal.ZERO;

    @ApiModelProperty("分配的实体信息")
    List<EntityModel> entityModelList = new ArrayList<>();

    @ApiModelProperty("分配的客户信息")
    List<PlcCaseInfo> caseInfo = new ArrayList<>();

    @ApiModelProperty("规则码Code")
    private String ruleCode;

    @ApiModelProperty("规则码Id")
    private Long ruleId;

    @ApiModelProperty("本次应分案数量")
    private Integer thisCaseCount;

    @ApiModelProperty("名下存量案件逾期总金额")
    private BigDecimal stockOverdueMoney = BigDecimal.ZERO;

    @ApiModelProperty("本轮分案是否参与")
    private Boolean allocatedFlag = true;

    @ApiModelProperty("已分配逾期天数")
    private Integer allocatedOverdueDays = 0;

    @ApiModelProperty("已分配逾期天数平均值")
    private Integer overdueDayAverage = 0;

    @ApiModelProperty("已分配金额平均值")
    private BigDecimal amountAverage = BigDecimal.ZERO;

    @ApiModelProperty("是否满足应分配数量 默认：false  满足为true")
    private Boolean flag = false;

    /**
     * 存量金额
     */
    private BigDecimal stockAmount = BigDecimal.ZERO;

    /**
     * 系数百分比
     */
    private BigDecimal proportionPercent = BigDecimal.ZERO;

    /**
     * 注水线金额
     */
    private BigDecimal waterInjectionAmount=BigDecimal.ZERO;

    /**
     * 需注水金额
     */
    private BigDecimal needInjectionAmount=BigDecimal.ZERO;

    /**
     * 切片算法场景下：当前切片已分配的案件数
     */
    private int currentSlicingNum = 0;

    /**
     * 切片算法场景下：当前切片的数量限制
     */
    private int currentSlicingLimitNum = 0;

    /**
     * 分配的金额类型,目前仅户数均分用到
     */
    private String amountType;


    /**
     * 存量案件数
     */
    private Integer stockCount = 0;

    /**
     * 差额率  差额率 = 总体差额 ÷ 平均金额
     */
    private BigDecimal differenceRate = BigDecimal.ZERO;

    /**
     * 件均金额差额   件均金额差额 = 总体差额 ÷ 件数差额
     */
    private BigDecimal avgDifferenceAmount = BigDecimal.ZERO;

    /**
     * 总体差额     总体差额=平均金额 -已分配总金额
     */
    private BigDecimal totalDifferenceAmount = BigDecimal.ZERO;

    /**
     * 件数差额     平均件数 - 已分配件数
     */
    private Integer differenceCount = 0;


    /**
     * 月度累计分案金额信息
     */
    private PlcMonthAllocatedRec monthAllocatedRecord;


    /**
     * 随机排序字段
     */
    private double randomValue;


    /**
     * 规则码上限
     */
    private Integer aiTransferManualLimit;

    /**
     * 是否达规则码上限
     */
    private Boolean aiTransferManualFlag = false;

}
