package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/12/23 11:00
 */
@Data
public class CaseTransferModel {

    @ApiModelProperty("经办代号")
    private String currentCollectorCode;

    @ApiModelProperty("经办姓名")
    private String currentCollectorRealName;

    @ApiModelProperty("分配实体数")
    private Integer entityNo;

    @ApiModelProperty("账户数")
    private Integer caseNo;

    @ApiModelProperty("分配实体金额")
    private BigDecimal caseMony;
}
