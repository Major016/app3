package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import java.util.List;

@Data
public class EmptyTaskDetailsQueryRequest {
    /*
     * 任务编号
     */
    private String taskId;

    /*
     * 客户号
     */
    private List<String> customers;

    /*
     * uid  用户id
     */
    private List<String> uids;

    /*
     * ruleCode  规则码
     */
    private List<String> ruleCodes;

    /*
     * strategy_code   决策吗
     */
    private List<String> strategyCodes;

    /*
     * status  状态
     */
    private String status;

    /*
     * 页码
     */
    private int pageNo;
    /*
     * 每页条数
     */
    private int pageSize;

}
