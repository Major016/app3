package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 搜索类型
 *
 * @author shijianpeng
 */
@Getter
public enum SearchType {
    /**
     * Real time overdue amount greater zero search type.
     */
    REAL_TIME_OVERDUE_AMOUNT_GREATER_ZERO(2, "逾期未结案"),
    /**
     * New case search type.
     */
    NEW_CASE(0, "新案"),
    /**
     * Old case search type.
     */
    OLD_CASE(1, "存量案"),
    /**
     * History case search type.
     */
    HISTORY_CASE(3, "历史案件");

    private final Integer code;
    private final String desc;

    SearchType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
