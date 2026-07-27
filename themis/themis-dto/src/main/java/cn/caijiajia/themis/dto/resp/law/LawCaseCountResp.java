package cn.caijiajia.themis.dto.resp.law;

import cn.caijiajia.themis.dto.vo.law.SmsTemplateVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 案件统计响应
 *
 * @author shijianpeng
 */
@Data
@ApiModel("案件统计响应")
public class LawCaseCountResp implements Serializable {
    private static final long serialVersionUID = 1780770266587032387L;
    @ApiModelProperty("公司简称")
    private String companyShortName;
    @ApiModelProperty("公司全称")
    private String companyFullName;
    @ApiModelProperty("客户数")
    private Long uidCount;
    @ApiModelProperty("案件笔数")
    private Long caseCount;
    @ApiModelProperty("案件总额（元）")
    private double lftRepPrcSum;
    @ApiModelProperty("案件状态")
    private String caseStatus;
    @ApiModelProperty("案件状态描述")
    private String caseStatusDesc;
    @ApiModelProperty("业务模式")
    private String lawsuitMode;
    @ApiModelProperty("业务模式-描述")
    private String lawsuitModeDesc;
    @ApiModelProperty("短信模板")
    private List<SmsTemplateVO> smsTemplates;
}
