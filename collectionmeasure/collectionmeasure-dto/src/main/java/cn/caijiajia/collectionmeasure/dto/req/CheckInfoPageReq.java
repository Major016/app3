package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckInfoPageReq extends PageRequest{

    private static final long serialVersionUID = -2913361291574197297L;

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("费用类型")
    private String feeName;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("账单编号")
    private String checkCode;

    @ApiModelProperty("批次编号")
    private String batchNo;

    @ApiModelProperty("最小发生时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date minBusinessTime;

    @ApiModelProperty("最大发生时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxBusinessTime;

    @ApiModelProperty("最大更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date minCheckUpdatedTime;

    @ApiModelProperty("最大更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxCheckUpdatedTime;

    @ApiModelProperty("对账单编号")
    private String statementAccountCode;

    @ApiModelProperty("根据供应商编码/简称，费用类型换取的费用编码列表")
    private List<String> feeCodes;

    @ApiModelProperty("供应商类型")
    private String supplierType;
}
