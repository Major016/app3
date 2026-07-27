package cn.caijiajia.aresplus.dto.req.person;

import cn.caijiajia.aresplus.dto.enums.person.ContactsPhoneType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * PersonalContactRequest
 * @author qiumingli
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
    private ContactsPhoneType phoneType;

    @ApiModelProperty(value = "联系人电话")
    @NotBlank(message = "联系人电话")
    private String contValue;

    @ApiModelProperty(value = "呼叫类型")
    private Integer callType;

    @ApiModelProperty(value = "号码来源")
    @NotBlank(message = "号码来源")
    private String mobSource;

    @ApiModelProperty(value = "申请原因")
    @NotBlank(message = "申请原因")
    private String applyReason;

    @ApiModelProperty(value = "附件id")
    private Long fileId;
}
