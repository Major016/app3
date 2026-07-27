package cn.caijiajia.themis.dto.resp.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * The type Law manual distribute count resp.
 *
 * @author shijianpeng
 */
@Data
@ApiModel("手动委案统计响应")
public class LawManualDistributeCountResp implements Serializable {
    private static final long serialVersionUID = -4628116444998836686L;
    @ApiModelProperty("债权主体")
    private String transferSubject;
    @ApiModelProperty("债权主体描述")
    private String transferSubjectDesc;
    @ApiModelProperty("案件笔数")
    private Integer caseCount;
    @ApiModelProperty("客户数")
    private Integer uidCount;
    @ApiModelProperty("案件总额（元）")
    private double lftRepPrcSum;
}
