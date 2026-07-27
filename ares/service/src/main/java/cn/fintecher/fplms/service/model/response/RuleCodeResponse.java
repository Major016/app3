package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.*;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Description 队列Response
 * @Date 2020/11/18 16:06
 **/
@Data
public class RuleCodeResponse {

    private Long id;

    @ApiModelProperty("规则code")
    private String ruleCode;

    @ApiModelProperty("规则码名称")
    private String ruleName;

    @ApiModelProperty(notes = "队列类型")
    private RuleCategory ruleCategory;

    @ApiModelProperty(notes = "启用状态")
    private CommonState status;

    @ApiModelProperty(notes = "锁定到期日期")
    private LockEndDate lockEndDate;

    @ApiModelProperty(notes = "到期日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date expireDate;

    @ApiModelProperty(notes = "到期日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date emptyTheDate;

    @ApiModelProperty("锁定月")
    private Integer expireMonth;

    @ApiModelProperty("锁定日")
    private Integer expireDay;

    @ApiModelProperty(notes = "资源填充方式")
    private DistributionMode distributionMode;

    @ApiModelProperty(notes = "描述")
    private String ruleRemark;

    @ApiModelProperty("创建人ID")
    private Long createdId;

    @ApiModelProperty("创建人姓名")
    private String createdRealName;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("修改人ID")
    private Long updatedId;

    @ApiModelProperty("修改人姓名")
    private String updatedRealName;

    @ApiModelProperty("修改时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("委外方式")
    private OutSourceWay outSourceWay;

    @ApiModelProperty(notes = "注水线维度")
    private InjectionType injectionType;

    @ApiModelProperty(notes = "承诺还款留存天数")
    private Integer ptpRetainedDays;

    private String handLevel;

    private Long outCompanyId;

    private Long deptId;

    private String aiSupplierCode;

    private Long aiTransferManualLimit;

    @ApiModelProperty(notes = "催收资源清空方式")
    private EmptyType emptyType;

    @ApiModelProperty("几月几号中的几号")
    private Integer dateNumber;

    @ApiModelProperty("月度累计分案金额清空：TRUE or FALSE")
    private Boolean middleMonthClear;

    @ApiModelProperty("是否配置了算法")
    private Boolean algorithmFlag = false;

    @ApiModelProperty("算法配置")
    private RuleCodeAlgorithmDTO algorithm;

    @ApiModelProperty("规则码案件分配模式，默认算法预分配")
    private String codeDistributeType;

    @ApiModelProperty("规则码案件分配模式，默认算法预分配")
    private String codeDistributeParam;

}
