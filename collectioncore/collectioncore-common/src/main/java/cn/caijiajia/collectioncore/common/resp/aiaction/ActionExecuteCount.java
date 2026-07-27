package cn.caijiajia.collectioncore.common.resp.aiaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 动作执行统计
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActionExecuteCount {

    /**
     * 总次数
     */
    private Long totalCount;

    /**
     * 成功次数
     */
    private Long successCount;
}
