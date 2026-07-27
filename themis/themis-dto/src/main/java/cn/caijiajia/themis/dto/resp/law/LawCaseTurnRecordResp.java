package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * The type Law case turn record resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/22
 */
@Data
@ApiModel(value = "LawCaseTurnRecordResp",description = "案件详情-委案流水响应实体")
public class LawCaseTurnRecordResp {
    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("类型")
    private String turnType;

    @ApiModelProperty("动作")
    private String action;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("委案到期日")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustEndDate;

    @ApiModelProperty("操作人")
    private String  updatedBy;
}

