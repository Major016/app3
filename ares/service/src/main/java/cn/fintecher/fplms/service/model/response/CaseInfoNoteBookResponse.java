package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CaseInfoNoteBookResponse {
    @ApiModelProperty("记事本")
    private String noteBook;
    @ApiModelProperty("手工标识")
    private List<HandWorkCodeResponse> handWorkCodeResponse;
}
