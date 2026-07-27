package cn.caijiajia.collectionmeasure.dto.req;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 绩效详单分页查询
 * @author qiumingli
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeasureReportPageReq extends PageRequest{
    @ApiModelProperty(value = "使用场景")
    private String scene;

    @ApiModelProperty(value = "详单月份 yyyy-MM")
    @JSONField(format = "yyyy年M月")
    private Date reportDate;

    @ApiModelProperty(value = "详单名称")
    private String reportName;

    @ApiModelProperty(value = "操作人")
    private String operator;

    @ApiModelProperty(value = "操作起始时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date operatorDateStart;

    @ApiModelProperty(value = "操作结束时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date operatorDateEnd;

    @ApiModelProperty(value = "业务线")
    private String tenantCode;

    @ApiModelProperty(value = "业务线集合")
    private List<String> tenantCodeList;
}
