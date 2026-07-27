package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Created by liang on 2020/11/27.
 */
@Data
@AllArgsConstructor
public class CaseInfoModel {

    @ApiModelProperty(value = "账户ID")
    private Long caseId;

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;
}
