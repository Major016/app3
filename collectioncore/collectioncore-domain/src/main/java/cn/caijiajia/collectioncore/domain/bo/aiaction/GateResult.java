package cn.caijiajia.collectioncore.domain.bo.aiaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ai策略动作准入网关结果
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GateResult {


    /**
     * 执行流水
     */
    private String gateSerial;


    /**
     * 执行结果
     */
    private String result;


    /**
     * 执行耗时
     */
    private Long gateLatencyMs;


}
