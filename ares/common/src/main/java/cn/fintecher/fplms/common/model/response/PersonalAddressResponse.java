package cn.fintecher.fplms.common.model.response;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.util.Date;

/**
 * @author
 */
@Data
public class PersonalAddressResponse {

    @ApiModelProperty(notes = "联系地址Id")
    private Long id;

    @ApiModelProperty(notes = "客户ID")
    private Long personalId;

    @ApiModelProperty(value = "联系人姓名")
    private String contName;

    @ApiModelProperty(value = "关系")
    private Relationship relation;

    @ApiModelProperty(value = "地址类型")
    private AddressType addressType;

    @ApiModelProperty(value = "地址状态")
    private AddressStatus addressStatus;

    @ApiModelProperty(value = "数据来源")
    private DataSource dataSource;

    @ApiModelProperty("全地址")
    private String fullAddress;

    @ApiModelProperty(value = "外访申请标识")
    private ApplyStatus applyStatus;

    @ApiModelProperty("工作单位")
    private String companyName;

    @ApiModelProperty("地址最后维护时间")
    private Date updateTime;

}
