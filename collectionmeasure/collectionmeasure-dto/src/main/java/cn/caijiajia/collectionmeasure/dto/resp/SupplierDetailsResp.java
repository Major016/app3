package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * @author wangdayong
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierDetailsResp {

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商全称")
    private String supplierFullName;

    @ApiModelProperty("统一社会信用编码")
    private String socialCreditCode;

    @ApiModelProperty("供应商联系人信息")
    private List<ContactInfoResp> contactInfo;

    @ApiModelProperty("供应商账户信息")
    private List<AccountInfoResp> accountInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContactInfoResp{
        @ApiModelProperty("姓名")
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
        private Boolean defaultContact;

        @ApiModelProperty("备注")
        private String remark;

        @ApiModelProperty("启用")
        private Boolean isEnable;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountInfoResp{

        @ApiModelProperty("账户名称")
        private String name;

        @ApiModelProperty("账户类型")
        private String accountType;

        @ApiModelProperty("用途")
        private String use;

        @ApiModelProperty("开户银行")
        private String bank;

        @ApiModelProperty("总行地址")
        private String headAddress;

        @ApiModelProperty("开户分支行")
        private String branchBank;

        @ApiModelProperty("联行号")
        private String correspondentNumber;

        @ApiModelProperty("账号")
        private String account;

        @ApiModelProperty("开户省份")
        private String province;

        @ApiModelProperty("开户城市")
        private String city;

        @ApiModelProperty("省市代码")
        private String provinceCityCode;

        @ApiModelProperty("状态")
        private String status;
    }
}
