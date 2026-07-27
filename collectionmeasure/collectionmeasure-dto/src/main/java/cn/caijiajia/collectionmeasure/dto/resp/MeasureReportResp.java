package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 绩效详单详情
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeasureReportResp {

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "使用场景")
    private String scene;

    @ApiModelProperty(value = "详单月份")
    @JSONField(format = "yyyy年M月")
    private Date reportDate;

    @ApiModelProperty(value = "详单名称")
    private String reportName;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "使用场景")
    private List<MeasureReportDetailResp> plans;

    @ApiModelProperty(value = "业务线")
    private String tenantCode;

    @ApiModelProperty(value = "业务线描述")
    private String tenantCodeDesc;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MeasureReportDetailResp {

        @ApiModelProperty(value = "方案code")
        private String planCode;

        @ApiModelProperty(value = "科目名称")
        private String subjectName;

        @ApiModelProperty(value = "方案名称")
        private String planName;

        @ApiModelProperty(value = "备注")
        private String remark;

        @ApiModelProperty(value = "计算类型")
        private String calculateType;

        @ApiModelProperty(value = "当月最新绩效日期")
        @JSONField(format = "yyyy-MM-dd")
        private Date latestMeasureDate;

        @ApiModelProperty(value = "排序")
        private Integer detailOrder;

    }

}
