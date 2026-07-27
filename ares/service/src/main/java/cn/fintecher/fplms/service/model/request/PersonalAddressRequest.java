package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.AddressStatus;
import cn.fintecher.fplms.common.enums.AddressType;
import cn.fintecher.fplms.common.enums.Relationship;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author
 */
@Data
public class PersonalAddressRequest {

    @ApiModelProperty(notes = "案件ID")
    @NotNull(message = "{caseId.is.required}")
    private Long caseId;

    @ApiModelProperty(value = "联系人关系 枚举")
    private Relationship relation;

    @ApiModelProperty(value = "联系人姓名")
    private String contName;

    @ApiModelProperty(value = "地址类型")
    private AddressType addressType;

    @ApiModelProperty(value = "地址状态")
    private AddressStatus addressStatus;

    @ApiModelProperty(value = "地区")
    private String areaId;

    @ApiModelProperty("全地址")
    private String fullAddress;

    @ApiModelProperty(value = "地区集合")
    private String[] areaIds;

}
