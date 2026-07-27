package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/26 9:58
 */
@Data
public class CaseNumberRequest {

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty(notes = "客户号")
    private String customerNo;

}
