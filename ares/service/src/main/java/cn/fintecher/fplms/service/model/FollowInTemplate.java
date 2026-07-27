package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import lombok.Data;

/**
 * @Description: 入催模板
 * @Author: chenxiang.xuan
 * @Date: 2021/3/18
 * @Version: 1.0
 */
@Data
public class FollowInTemplate {

    @ReportAnno(name = "请求方式（账户号或者客户号）")
    private String a;

    @ReportAnno(name = "账号（账户号或者客户号）", sort = 2)
    private String b;

    @ReportAnno(name = "客户姓名（选填）", sort = 3)
    private String c;

}
