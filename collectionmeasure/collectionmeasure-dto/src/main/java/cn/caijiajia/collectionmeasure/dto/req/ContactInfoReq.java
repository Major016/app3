package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


/**
 * @author sukailiang
 * @date 2023/09/08
 * description: ContactInfoReq
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactInfoReq {

    @ApiModelProperty("姓名")
    @NotBlank(message = "姓名不能为空")
    private String name;

    @ApiModelProperty("联系人类型")
    private String contactType;

    @ApiModelProperty("部门")
    private String department;

    @ApiModelProperty("职务")
    private String job;

    @ApiModelProperty("移动电话")
    private String mobile;

    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("办公电话")
    private String officeTel;

    @ApiModelProperty("默认联系人")
    @NotNull(message = "默认联系人不能为空")
    private Boolean defaultContact;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("启用")
    @NotBlank(message = "启用状态不能为空")
    private String isEnable;
}
