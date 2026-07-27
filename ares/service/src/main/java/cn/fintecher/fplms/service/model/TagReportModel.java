package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import cn.fintecher.fplms.common.enums.TagLevel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 标签报表导出模型
 * @Date: 3:25 下午 2020/12/4
 */

@Data
public class TagReportModel {
    @ApiModelProperty(value = "日期")
    @ReportAnno(name = "日期", sort = 1)
    private Date date;

    @ApiModelProperty(value = "委案批次号")
    @ReportAnno(name = "委案批次号", sort = 2)
    private String batchNumber;

    @ApiModelProperty(value = "委案月")
    @ReportAnno(name = "委案月", sort = 3)
    private String month;

    @ApiModelProperty(value = "客户号")
    @ReportAnno(name = "客户号", sort = 4)
    private String personalNo;

    @ApiModelProperty(value = "实体号")
    @ReportAnno(name = "实体号", sort = 5)
    private String entityNo;

    @ApiModelProperty(value = "账户号")
    @ReportAnno(name = "账户号", sort = 6)
    private String caseNumber;

    @ApiModelProperty(value = "客户姓名")
    @ReportAnno(name = "客户姓名", sort = 7)
    private String personalName;

    @ApiModelProperty(value = "证件类型")
    @ReportAnno(name = "证件类型", sort = 8)
    private PersonalIdType idType;

    @ApiModelProperty(value = "证件号码")
    @ReportAnno(name = "证件号码", sort = 9)
    private String idCard;

    @ApiModelProperty(value = "变更时间")
    @ReportAnno(name = "时间", sort = 10, patten = "yyyy-MM-dd HH:mm:ss")
    private Date operateTime;

    @ApiModelProperty(value = "标签类型")
    @ReportAnno(name = "类型", sort = 11)
    private TagLevel tagLevel;

    @ApiModelProperty(value = "标签代码")
    @ReportAnno(name = "标签代号", sort = 12)
    private String code;

    @ApiModelProperty(value = "标签名称")
    @ReportAnno(name = "标签名称", sort = 13)
    private String tagName;

    @ApiModelProperty(value = "生效时间")
    @ReportAnno(name = "生效时间", sort = 14)
    private Date effectDate;

    @ApiModelProperty(value = "失效时间")
    @ReportAnno(name = "失效时间", sort = 15)
    private Date invalidDate;
}
