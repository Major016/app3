package cn.caijiajia.themis.dto.vo.workOrder;


import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 流水
 *
 * @author shijianpeng
 */
@ApiModel(description = "流水")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderHandleRecordVO implements Serializable {
    private static final long serialVersionUID = 1790764861069791993L;
    @ApiModelProperty("处理时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date handleTime;
    @ApiModelProperty("处理类型")
    private String handleType;
    @ApiModelProperty("处理类型-描述")
    private String handleTypeDesc;
    @ApiModelProperty("沟通号码")
    private String contactMobile;
    @ApiModelProperty("处理结果")
    private String contactResult;
    @ApiModelProperty(value = "处理意见")
    private String handleResult;
    @ApiModelProperty("录音地址id")
    private Long callRecordId;
    @ApiModelProperty("是否存在录音")
    private Boolean isPlay;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("操作人")
    private String operatorName;
    @ApiModelProperty("是否存在下载文件")
    private Boolean isDownload;
    @ApiModelProperty("下载文件id")
    private String downloadFileId;
}

