package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CollectionHistoryRecord {

    @ApiModelProperty("处理内容")
    private Integer code;

    @ApiModelProperty("录入催记人员名称")
    private String errorLevel;

    @ApiModelProperty("录入时间")
    private String message;

    @ApiModelProperty("处理结果")
    private Integer status;

    @ApiModelProperty("录音文件")
    private String recordUri;
}
