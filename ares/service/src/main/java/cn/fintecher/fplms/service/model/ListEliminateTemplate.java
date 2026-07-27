package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import lombok.Data;

@Data
public class ListEliminateTemplate {

    @ReportAnno(name = "序号")
    private String a;

    @ReportAnno(name = "客户号", sort = 2)
    private String b;

    @ReportAnno(name = "账户号", sort = 3)
    private String c;

    @ReportAnno(name = "剔除渠道", sort = 4)
    private String d;

    @ReportAnno(name = "有效期", sort = 5)
    private String e;

    @ReportAnno(name = "剔除注记", sort = 6)
    private String f;

    @ReportAnno(name = "剔除类型", sort = 7)
    private String g;

}
