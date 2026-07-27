package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CaseNoteBookRequest {
    @ApiModelProperty("分案ID")
    private Long caseInfoRecordId;
    @ApiModelProperty("记事本")
    private String noteBook;
}
