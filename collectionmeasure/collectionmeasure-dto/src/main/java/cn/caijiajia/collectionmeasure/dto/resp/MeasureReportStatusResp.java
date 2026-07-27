package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 详单状态
 * @author qiumingl
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeasureReportStatusResp {
    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("taskId")
    private String taskId;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
