package cn.caijiajia.aresplus.dto.vo.workOrder;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 投诉处理
 *
 * @author shijianpeng
 */
@Data
public class ComplaintDealVO {
    @ApiModelProperty(value = "疑似黑产标记")
    private String darkIndustryMark;
    @ApiModelProperty(value = "处理方式")
    private String dealType;
    @ApiModelProperty(value = "结案类型")
    private String closureType;
    @ApiModelProperty(value = "责任人")
    private String liableStaffId;
    @ApiModelProperty(value = "投诉归属日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date complaintAttributionDate;
    @ApiModelProperty(value = "催收阶段")
    private String collectionStage;
    @ApiModelProperty(value = "机构名称")
    private String deptName;
}