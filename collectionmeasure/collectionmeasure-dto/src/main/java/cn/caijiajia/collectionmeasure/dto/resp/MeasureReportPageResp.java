package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 绩效详单分页结果
 * @author qiumingli
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeasureReportPageResp {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("详单名称")
    private String reportName;

    @ApiModelProperty("详单月份")
    @JSONField(format = "yyyy年M月")
    private Date reportDate;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("操作人")
    private String operator;

    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date operateTime;

    @ApiModelProperty("类型")
    private String scene;

    @ApiModelProperty("业务线")
    private String tenantCode;

    @ApiModelProperty("业务线描述")
    private String tenantCodeDesc;
}
