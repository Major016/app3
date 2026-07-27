package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class Certificate {

    @ApiModelProperty(value = "工单号")
    private String bpmNo;

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "凭证文件名")
    private String name;
}
