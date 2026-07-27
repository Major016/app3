package cn.caijiajia.aresjob.config;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

@SwitchConf
@Getter
public class SwitchConfigs {
    // 电催新算法业务开关
    @SwitchElement(name = "ares_tel_new_algorithm_switch")
    public Integer aresTelNewAlgorithmSwitch = 0;

    @SwitchElement (name = "ares_ai_transfer_stopCall_switch")
    public Integer aresAiTransferStopCallSwitch= 1;

    /**
     * 自研呼叫中心账号分配任务开关
     */
    @SwitchElement (name = "ares_hecc_agent_adjust_task_switch")
    public Integer aresHeccAgentAdjustTaskSwitch= 0;


    /**
     * ai小结线程执行开关 0 可以执行 1 不能执行
     */
    @SwitchElement (name = "aresjob_ai_summary_thread_execute_switch")
    public Integer aiSummaryThreadExecuteSwitch= 0;
}
