package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: jian.li
 * @Description: 催收员数据
 * @Date 2018/9/17
 */

@Data
public class CollectorDistributionModel {

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "真实姓名")
    private String realName;

    @ApiModelProperty(value = "当前案件数")
    private Integer currentNum;

    @ApiModelProperty(value = "当前案件总金额")
    private BigDecimal currentAmt;

    @ApiModelProperty(value = "机构ID")
    private Long deptId;

    @ApiModelProperty("机构名称")
    private String deptName;

    @ApiModelProperty("机构Code码")
    private String deptCode;

    /**
     * 分配之后的数量
     */
    @ApiModelProperty(value = "案件总金额")
    private BigDecimal sumAmt;

    @ApiModelProperty(value = "案件本金 可能弃用")
    private BigDecimal caseCapital = new BigDecimal(0);

    @ApiModelProperty(value = "案件总本金")
    private BigDecimal sumCapital;

    @ApiModelProperty(value = "案件总数量")
    private Integer sumNum;

    /**
     *  分配模式执行结果
     */
    @ApiModelProperty(value = "案件数量")
    private Integer num;

    @ApiModelProperty(value = "金额")
    private BigDecimal amt = new BigDecimal(0);

    @ApiModelProperty(value = "分配的案件id")
    private List<Long> caseIds = new ArrayList<>();
}
