package cn.caijiajia.aresplus.dto.enums;


public enum CompareStatus implements EnumMessage {
    /**
     * 标记新数据
     */
    NEW,
    /**
     * 标记变更数据
     */
    CHANGE,
    /**
     * 标记没有变更
     */
    NO_CHANGE,
    /**
     * 标记移除数据
     */
    REMOVE

}
