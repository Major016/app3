package cn.caijiajia.aresjob.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutFollowupRecordModel {

    @ApiModelProperty("催收操作时间")
    //@ExcelProperty(value = "催收操作时间")
    private String followupAtsStr;

    @ApiModelProperty("UID")
    //@ExcelProperty(value = "UID")
    private String uid;

    @ApiModelProperty("催收动作类型")
    //@ExcelProperty(value = "催收动作类型")
    private String followupType;

    @ApiModelProperty("联系人姓名")
    //@ExcelProperty(value = "联系人姓名")
    private String contName;

    @ApiModelProperty("联系人类型")
    //@ExcelProperty(value = "联系人类型")
    private String contactRelation;

    @ApiModelProperty("总结码")
    //@ExcelProperty(value = "总结码")
    private String summaryCode;

    @ApiModelProperty("备注")
    //@ExcelProperty(value = "备注")
    private String remark;

    @ExcelIgnore
    private String companyCode;
    @ExcelIgnore
    private Date followupAt;


}
