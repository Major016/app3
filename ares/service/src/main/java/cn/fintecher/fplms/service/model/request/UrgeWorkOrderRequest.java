package cn.fintecher.fplms.service.model.request;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: gufeng
 * @Description: 催办案件request
 * @Date 2022/03/01
 */
@Data
public class UrgeWorkOrderRequest {

    @ApiModelProperty(value = "工单号")
    private String bpmNo;

    @ApiModelProperty(value = "姓名")
    private String urgeName;

    @ApiModelProperty(value = "催单备注")
    private String remark;

    @ApiModelProperty(value = "催办附件")
    private FileInfo fileInfo;
}
