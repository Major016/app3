package cn.caijiajia.collection.common.req.yundianmao;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/9 16:54
 * @Description: 更新云电猫请求结构体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UpdateCaseReq {

    private String token;//令牌
    private List<Case> cases;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class Case {
        private String batchNo; //批次号
        private String caseId; //案件进件号
        private String caseStatus; //案件状态值：能传“停催”、“核实还款”、“推送返回的更新参数值”（“0”代表核实失败;“1”代表核实成功）。
        private String totalPenalty; //罚滞总额
        private String lastRepayAmount; //最近一次还款金额
        private String overdueAmount; //逾期总额
        private Integer overdueDates; //逾期天数
        private String lastRepayDate; //最近一次还款时间
        private String planDays; //催收天数
    }

}
