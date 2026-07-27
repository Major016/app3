package cn.caijiajia.collectionmeasure.dto.req;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 绩效详单新增pojo
 * @author qiumingli
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeasureReportAddOrUpdateReq {

    @ApiModelProperty(value = "id 修改的时候必填")
    private Long id;

    @ApiModelProperty(value = "使用场景")
    @NotEmpty(message = "使用场景不能为空")
    private String scene;

    @ApiModelProperty(value = "详单月份 yyyy年M月")
    @NotNull(message = "详单月份不能为空")
    @JSONField(format = "yyyy年M月")
    private Date reportDate;

    @ApiModelProperty(value = "详单名称")
    @NotEmpty(message = "详单名称不能为空")
    private String reportName;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "详单明细list")
    @NotNull(message = "详单明细不能为空")
    private List<MeasureReportDetailReq> plans;

    @ApiModelProperty(value = "业务线")
    private String tenantCode;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MeasureReportDetailReq {

        @ApiModelProperty(value = "方案code")
        @NotEmpty(message = "方案code不能为空")
        private String planCode;

        @ApiModelProperty(value = "科目名称")
        @NotEmpty(message = "科目名称不能为空")
        private String subjectName;

        @ApiModelProperty(value = "排序")
        @NotNull(message = "排序不能为空")
        private Integer detailOrder;
    }
}
