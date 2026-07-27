package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.PhoneType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author
 */
@Data
public class PersonalContactRequest {

    @ApiModelProperty(notes = "案件ID")
    @NotNull(message = "{caseNumber.is.required}")
    private String caseNumber;

    @ApiModelProperty(value = "社会关系")
    @NotBlank(message = "社会关系为空")
    private String socialRelation;

    @ApiModelProperty(value = "社会关系号码平台code")
    @NotBlank(message = "社会关系为空")
    private String socialRelationCode;

    @ApiModelProperty(value = "号码类型")
    @NotBlank(message = "号码类型为空")
    private String contactRelation;

    @NotBlank(message = "号码平台code")
    private String contactRelationCode;

    @ApiModelProperty(value = "联系人姓名")
    @NotBlank(message = "联系人姓名为空")
    private String contName;

    @ApiModelProperty(value = "电话类型")
    @NotNull(message = "电话类型为空")
    private PhoneType phoneType;

    @ApiModelProperty(value = "联系人电话")
    @NotBlank(message = "联系人电话")
    private String contValue;

    @ApiModelProperty(value = "呼叫类型")
    private Integer callType;


}
