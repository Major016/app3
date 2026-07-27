package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.enums.EliminateType;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @ClassName: EliminateModel

 * @Author: xixi.wang
 * @Date: 2020/12/17 14:57
 * @Version: 1.0
 * @Description:
 */
@Data
public class EliminateModel {

    @ApiModelProperty("日期")
    @ReportAnno(name = "日期")
    private Date effectiveDate;

    @ApiModelProperty(value = "委案批次号")
    @ReportAnno(name = "委案批次号", sort = 2)
    private String batchNumber;

    @ApiModelProperty(value = "委案月")
    @ReportAnno(name = "委案月", sort = 3)
    private String month;

    @ApiModelProperty(notes = "客户号")
    @ReportAnno(name = "客户号", sort = 4)
    private String personalNo;

    @ApiModelProperty(value = "实体号")
    @ReportAnno(name = "实体号", sort = 5)
    private String entityNo;

    @ApiModelProperty("账户号")
    @ReportAnno(name = "账户号", sort = 6)
    private String caseNumber;

    @ApiModelProperty("客户姓名")
    @ReportAnno(name = "客户姓名", sort = 7)
    private String personalName;

    @ApiModelProperty(value = "证件类型")
    @ReportAnno(name = "证件类型", sort = 8)
    private PersonalIdType idType;

    @ApiModelProperty(value = "证件号码")
    @ReportAnno(name = "证件号码", sort = 9)
    private String idNumber;

    @ApiModelProperty("剔除类型")
    @ReportAnno(name = "剔除类型", sort = 10)
    private EliminateType eliminateType;

    @ApiModelProperty("策略代码")
    @ReportAnno(name = "剔除代码", sort = 11)
    private String strategyNo;

    @ApiModelProperty("剔除渠道")
    @ReportAnno(name = "剔除渠道", sort = 12)
    private ChannelType eliminateChannel;


}
