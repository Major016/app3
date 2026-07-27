package cn.caijiajia.textengine.common.domain.log;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 机器人延迟耗时指标
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RobotLatencyMetrics {


    /**
     * 是不是首轮对话 1 是 0否
     */
    private String isFistChat;



    /**
     * 执行耗时（毫秒）
     */
    @JSONField(serialize = false,deserialize = false)
    private Long latencyMs;
}
