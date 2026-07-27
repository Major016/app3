package cn.caijiajia.aresplus.dto.resp.workOrder;


import cn.caijiajia.aresplus.dto.enums.WorkOrderHandleType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * WorkOrderHandleRecordBo
 */
@Data
public class WorkOrderHandleRecordResp {

    @ApiModelProperty("处理时间")
    private Date handleTime;

    @ApiModelProperty("处理类型")
    private WorkOrderHandleType handleType;

    @ApiModelProperty("沟通号码")
    private String contactMobile;

    @ApiModelProperty("处理结果")
    private String contactResult;

    @ApiModelProperty("录音地址id")
    private Long callRecordId;

    @ApiModelProperty("是否存在录音")
    private Boolean isPlay;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("操作人")
    private String operatorName;

    @ApiModelProperty("处理类型名称")
    private String handleTypeName;

    @ApiModelProperty("是否存在下载文件")
    private Boolean isDownload;
    @ApiModelProperty("下载文件id")
    private String downloadFileId;
}
