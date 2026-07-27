package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ReportType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 导出报表请求参数
 * @Date: 2:47 下午 2020/12/4
 */

@Data
public class ExportReportRequest {
    //自己加自己需要的枚举
    @ApiModelProperty(value = "报表类型")
    private ReportType reportType;

    @ApiModelProperty(value = "起始时间")
    private Date beginDate;

    @ApiModelProperty(value = "截止时间")
    private Date endDate;

    @ApiModelProperty(value = "报表名称")
    private String reportName;
}
