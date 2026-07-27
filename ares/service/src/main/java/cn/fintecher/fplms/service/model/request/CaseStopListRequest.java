package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 案件停催列表查询前端请求参数
 */
@Data
public class CaseStopListRequest {
    private List<String> caseNumber;//客户号
    private List<String> uid;
    private String customerName;//客户名
    private String applyRealName;//申请人
    private String removeRealName;//解除申请人
    private Date stopExpireDateStart;//停催到期开始
    private Date stopExpireDateEnd;//停催到期结束
    private Date stopOverDateStart;//停催开始开始
    private Date stopOverDateEnd;//停催开始结束
    //private ApplyStatus applyStatus,//申请状态
    private String applyReason;//停催原因
    //private String sortType;//排列顺序
    private Integer dueDaysStart;//到期天数开始
    private Integer dueDaysEnd;//到期天数结束
    private String stopStatus;//停催状态
    private Integer page = 0;
    private Integer size = 50;
    private Sort sort;

    @Data
    public static class Sort {
        private String dueDays;
    }
}
