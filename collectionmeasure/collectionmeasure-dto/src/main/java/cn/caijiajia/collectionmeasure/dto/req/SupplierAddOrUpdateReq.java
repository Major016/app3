package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

/**
 * @author sukailiang
 * @date 2023/09/08
 * description: SupplierAddReq
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierAddOrUpdateReq {

    @Valid
    @ApiModelProperty("供应商基本信息")
    private SupplierBasicInfoReq supplierBasicInfo;
    @Valid
    @ApiModelProperty("供应商联系人信息")
    private List<ContactInfoReq> contactInfo;

    @ApiModelProperty("供应商账户信息")
    private List<AccountInfoReq> accountInfoReq;

    @ApiModelProperty("供应商材料信息")
    private List<AttachmentReq> attachmentReq;
}
