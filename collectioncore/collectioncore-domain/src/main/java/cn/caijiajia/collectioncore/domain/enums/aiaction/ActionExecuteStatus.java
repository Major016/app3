package cn.caijiajia.collectioncore.domain.enums.aiaction;

/**
 * ai策略动作执行状态枚举
 *
 * @author yaosongbing
 **/
public enum ActionExecuteStatus {

    PENDING,

    DISPATCHED,

    EXECUTING,

    SUCCESS,

    FAILED,

    TIMEOUT,

    IGNORE

}
