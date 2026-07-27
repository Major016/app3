package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * PersonInfoResponse
 */
@Data
public class PersonInfoResponse {
    @ApiModelProperty("邮箱")
    private String email;
    @ApiModelProperty("证件地址")
    private String identAddress;
    @ApiModelProperty("证件号")
    private String idCard;
    @ApiModelProperty("公司名称")
    private String companyName;
    @ApiModelProperty("卡号")
    private String cardNo;
    @ApiModelProperty("号码")
    private String phone;
    @ApiModelProperty("图片")
    private String img;
}
