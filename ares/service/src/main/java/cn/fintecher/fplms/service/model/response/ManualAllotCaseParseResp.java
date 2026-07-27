package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.ManualCaseNumberModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * ManualAllotCaseParseResp
 *
 * @author shijianpeng
 */
@Data
public class ManualAllotCaseParseResp implements Serializable {
    private static final long serialVersionUID = 5254621993425155469L;
    @ApiModelProperty("上传分配-错误信息")
    private String errorMsg;
    @ApiModelProperty(notes = "需要转派的客户号")
    private List<String> caseNumbers;
    @ApiModelProperty(notes = "需要转派的客户信息")
    private List<ManualCaseNumberModel> allotCases;
    @ApiModelProperty("上传分配-返回案件数量")
    private Integer caseSum;
    @ApiModelProperty("上传分配-返回案件的逾期总金额")
    private BigDecimal overdueAmountSum;
}