package cn.caijiajia.themis.dto.resp.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 案件统计响应
 *
 * @author shijianpeng
 */
@Data
@ApiModel("案件统计响应")
public class LawCaseTagCountResp implements Serializable {
    private static final long serialVersionUID = 1780770266587032387L;
    @ApiModelProperty("公司全称")
    private String companyFullName;
    @ApiModelProperty("客户数")
    private Long uidCount;
    @ApiModelProperty("案件笔数")
    private Long caseCount;
    @ApiModelProperty("案件总额（元）")
    private double lftRepPrcSum;
}
