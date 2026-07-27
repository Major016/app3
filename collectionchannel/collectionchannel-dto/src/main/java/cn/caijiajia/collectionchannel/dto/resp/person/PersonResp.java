package cn.caijiajia.collectionchannel.dto.resp.person;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 客户信息
 *
 * @author shijianpeng
 */
@ApiModel("客户信息响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class PersonResp extends BaseResp {
    private static final long serialVersionUID = 7035499587040875470L;
    @ApiModelProperty("年龄")
    private String age;
    @ApiModelProperty("民族")
    private String customerNation;
    @ApiModelProperty("学历")
    private String educationDegree;
    @ApiModelProperty("婚姻状况")
    private String marriage;
    @ApiModelProperty("身份证")
    private String idCard;
    @ApiModelProperty("证件地址")
    private String idCardAddress;
    @ApiModelProperty("公司名称")
    private String companyName;
    @ApiModelProperty("审核通过时间")
    private String verifyTime;
    @ApiModelProperty("默认扣款卡银行")
    private String defaultDeductBankName;
    @ApiModelProperty("默认扣款卡号")
    private String defaultDeductCardNo;
    @ApiModelProperty("邮件")
    private String email;
    @ApiModelProperty("姓名")
    private String name;
    @ApiModelProperty("手机号")
    private String mobile;

}
