package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author: chengyuanbo
 * @Description: 案件备注置顶Request
 * @Date 2020/12/01
 */
@Data
public class CaseRemarkUpdateRequest {

    @NotNull(message = "案件ID为空")
    @ApiModelProperty(value = "案件id")
    private Long caseId;

    @NotNull(message = "更新类型值为空")
    @ApiModelProperty(value = "1-置顶,2-取消置顶")
    private Long type;

    @ApiModelProperty(value = "备注id")
    @NotNull(message = "标注ID为空")
    private Long remarkId;
}
