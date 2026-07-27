package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: xiaqun
 * @Description: 客群标签导入模板
 * @Date: 11:15 2021/1/15
 */

@Data
public class PersonalTagImportModel {
    @ApiModelProperty(value = "客户号")
    @ReportAnno(name = "客户号", sort = 1)
    private String personalNo;

    @ApiModelProperty(value = "需要释放的标签")
    @ReportAnno(name = "需要释放的标签", sort = 2)
    private String delTag;

    @ApiModelProperty(value = "需要新增的标签")
    @ReportAnno(name = "需要新增的标签", sort = 3)
    private String addTag;

    @ApiModelProperty(value = "调整注记")
    @ReportAnno(name = "调整注记", sort = 4)
    private String note;
}
