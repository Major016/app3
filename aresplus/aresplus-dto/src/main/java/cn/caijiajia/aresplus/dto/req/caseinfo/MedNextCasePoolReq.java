package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 调解案件池上一个下一个
 *
 * @author shijianpeng
 */
@ApiModel("调解案件池上一个下一个")
@EqualsAndHashCode(callSuper = true)
@Data
public class MedNextCasePoolReq extends MedBaseCasePoolReq {
    @ApiModelProperty("案件池：1个人 2团队")
    private Integer type;
    @ApiModelProperty("当前客户号")
    private String currentCaseNumber;
}