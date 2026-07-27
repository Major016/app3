package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import lombok.Data;

/**
 * @Description: 出催模板
 * @Author: chenxiang.xuan
 * @Date: 2021/3/18
 * @Version: 1.0
 */
@Data
public class FollowOutTemplate {

    @ReportAnno(name = "客户号")
    private String a;

    @ReportAnno(name = "客户姓名（选填）", sort = 2)
    private String b;
}
