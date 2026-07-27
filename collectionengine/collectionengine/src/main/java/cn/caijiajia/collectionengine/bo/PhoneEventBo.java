package cn.caijiajia.collectionengine.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * The type Phone event bo.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "PhoneEventBo")
public class PhoneEventBo {
    @NotBlank(message = "caseNumber is not null")
    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "联系人关系")
    private String socialRelation;

    @ApiModelProperty(value = "电话号码")
    private String phone;

    @ApiModelProperty(value = "事件类型")
    private String eventType;

    private String bizSerial;
}
