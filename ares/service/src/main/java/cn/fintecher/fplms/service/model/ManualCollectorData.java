package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author
 */
@Data
public class ManualCollectorData implements Serializable {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "催收员真实姓名")
    private String realName;

    @ApiModelProperty(value = "以往案件数量")
    private Integer num;

    @ApiModelProperty(value = "以往欠款金额")
    private BigDecimal amt;

    @ApiModelProperty(value = "持有案件本金")
    private BigDecimal capital;

    @ApiModelProperty(value = "分配好的案件")
    private List<ManualCaseData> readyCaseList = new ArrayList<>();

    @ApiModelProperty(value = "是否已经计算")
    private boolean calculation;


    /**
     * 该方法只能计算一次
     */
    public void calculateData() {
        if (this.calculation){
            return;
        }
        this.num += this.readyCaseList.size();
        this.readyCaseList.forEach(e -> {
            this.amt = this.amt.add(e.getAmt());
            this.capital = this.capital.add(e.getCapital());
        });
        calculation = true;
    }

    public Integer readyCaseNum() {
        return this.readyCaseList.size();
    }

    public BigDecimal readyCaseAmt() {
        return this.readyCaseList.stream().map(ManualCaseData::getAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal readyCapital() {
        return this.readyCaseList.stream().map(ManualCaseData::getCapital).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
