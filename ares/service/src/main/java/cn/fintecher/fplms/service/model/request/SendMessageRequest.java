package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author
 */
@Data
public class SendMessageRequest {

    @ApiModelProperty(notes = "案件ID")
    @NotNull(message = "{caseId.is.required}")
    private Long caseId;

    @ApiModelProperty(notes = "选择的联系人")
    private List<Long> contIds;

    @ApiModelProperty(notes = "选择的联系人")
    private Long contId;

    @ApiModelProperty(notes = "模板Id")
    private Long templateId;

}
