package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * The type Law case progress list resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/23
 */
@Data
@ApiModel(value = "LawCaseProgressListResp",description = "案件进展列表响应实体")
public class LawCaseProgressListResp {
    @ApiModelProperty("进展id")
    private Long id;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("案件进展")
    private String progressType;

    @ApiModelProperty("公司code")
    private String companyCode;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新人")
    private String  updatedBy;

    @ApiModelProperty("是否可编辑")
    private int editable = 0;

    @ApiModelProperty("是否可查看")
    private int readable = 0;
}
