package cn.caijiajia.themis.dto.resp.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * The type Law leave count resp.
 *
 * @author shijianpeng
 */
@Data
@ApiModel("留案统计响应")
public class LawLeaveCountResp implements Serializable {
    private static final long serialVersionUID = 6116984644979000887L;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("客户数")
    private Integer uidCount;
    @ApiModelProperty("案件笔数")
    private Integer caseCount;
    @ApiModelProperty("案件总额（元）")
    private double lftRepPrcSum;
}
