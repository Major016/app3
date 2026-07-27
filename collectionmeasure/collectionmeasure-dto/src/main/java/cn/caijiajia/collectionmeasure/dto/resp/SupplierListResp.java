package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierListResp {

    private Long id;

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("供应商名称")
    private String supplierFullName;

    @ApiModelProperty("供应商类型")
    private String supplierType;

    @ApiModelProperty("供应商状态")
    private String supplierStatus;

    @ApiModelProperty("注册资金")
    private String registeredCapital;

    @ApiModelProperty("经办人")
    private String staff;

    @ApiModelProperty("准入日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date admissionDate;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
