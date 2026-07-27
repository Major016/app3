package cn.caijiajia.aresplus.dto.vo.workOrder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 流水
 *
 * @author shijianpeng
 */
@ApiModel(description = "流水")
@Data
public class WorkOrderHandleRecordVO implements Serializable {
    private static final long serialVersionUID = 1790764861069791993L;
    @ApiModelProperty("处理时间")
    private Date handleTime;
    @ApiModelProperty("处理类型")
    private String handleType;
    @ApiModelProperty("处理类型-描述")
    private String handleTypeDesc;
    @ApiModelProperty("联系号码")
    private String contactMobile;
    @ApiModelProperty("处理结果")
    private String contactResult;
    @ApiModelProperty(value = "处理意见")
    private String handleResult;
    @ApiModelProperty("处理人")
    private String operatorName;
    @ApiModelProperty("备注")
    private String remark;
    // 操作
    @ApiModelProperty("是否存在录音")
    private Boolean isPlay;
    @ApiModelProperty("录音地址id")
    private Long callRecordId;
    @ApiModelProperty("是否存在下载文件")
    private Boolean isDownload;
    @ApiModelProperty("下载文件id")
    private String downloadFileId;
    @ApiModelProperty("是否展示感叹号")
    private Boolean isView;
}
