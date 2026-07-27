package cn.fintecher.fplms.common.model.strategy;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserMiniModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;
import java.util.List;


/**
 * @Author: jian.li
 * @Description: 策略Model 跨服务调用传递
 * @Date 2018/11/26
 */
@Data
public class StrategyModel {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty(value = "策略名称")
    private String name;

    @ApiModelProperty(value = "策略状态")
    private StrategyStatus strategyStatus;

    @ApiModelProperty(value = "执行频率")
    @Enumerated(EnumType.STRING)
    private ExecutionFrequency executionFrequency;

    @ApiModelProperty(value = "开始时间")
    private Date startDate;

    @ApiModelProperty(value = "结束时间")
    private Date endDate;

    @ApiModelProperty(value = "间隔时间")
    private Integer intervals;

    @ApiModelProperty(value = "时间类型")
    private TimeType timeType;

    @ApiModelProperty(value = "公式JSON")
    private String formulaJson;

    @ApiModelProperty(value = "公式")
    private String formula;

    @ApiModelProperty(value = "分案策略")
    @Enumerated(EnumType.STRING)
    private DistributeMode distributeMode;

    @ApiModelProperty(value = "分配方式")
    @Enumerated(EnumType.STRING)
    private AssignModel assignModel;

    @ApiModelProperty(value = "指定部门ID")
    private Long departmentId;

    @ApiModelProperty(value = "指定催收员集合")
    private List<UserMiniModel> users;

    @ApiModelProperty("下次运行时间")
    private Date afterDate;

    @ApiModelProperty(value = "公司CODE")
    private String companyCode;

    @ApiModelProperty("获取案件案件池类型")
    @Enumerated(EnumType.STRING)
    private List<CasePoolType> casePoolTypes;

    @ApiModelProperty(value = "分配到案件池类型")
    @Enumerated(EnumType.STRING)
    private DistributeType distributeType;

    @ApiModelProperty(value = "委外方ID")
    private List<Long> outsourceIds;

    @ApiModelProperty(value = "委外到期时间间隔")
    private Integer outEndCycle;

    @ApiModelProperty(value = "催收天数")
    private Integer collectionDays;

}
