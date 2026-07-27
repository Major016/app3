package cn.fintecher.fplms.service.model;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author
 */
@Data
public class ApplyErrorMessage {

    @ApiModelProperty(value = "案件ID")
    private Long caseId;

    @ApiModelProperty(value = "申请号")
    private String caseNumber;

    @ApiModelProperty(value = "message")
    private String message;

    private ApplyErrorMessage(Long caseId, String caseNumber, String message) {
        this.caseId = caseId;
        this.caseNumber = caseNumber;
        this.message = message;
    }

    public static ApplyErrorMessage create(Long caseId, String caseNumber, String message) {
        return new ApplyErrorMessage(caseId, caseNumber, message);
    }
}
