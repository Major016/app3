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
public class LawCaseSmsCountResp implements Serializable {
    private static final long serialVersionUID = 1780770266587032387L;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("债权主体")
    private String transferSubject;
    @ApiModelProperty("债权主体描述")
    private String transferSubjectDesc;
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
    @ApiModelProperty("短信模板")
    private List<SmsTemplateVO> smsTemplates;
}
