package cn.caijiajia.collection.common.resp.daihoubang;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueryTaskResultResp extends DhbBaseResp{

    /**
     * 调用结果说明
     */
    private String result;

    /**
     * 处理案件数量
     */
    private Integer caseCount;

    /**
     * 任务Id
     */
    private String taskId;

    /**
     * 任务状态
     * 初始状态，task_start
     * 任务成功，success
     * 任务失败，failure
     */
    private String taskStatus;

}
