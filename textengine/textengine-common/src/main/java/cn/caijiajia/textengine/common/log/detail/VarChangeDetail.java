package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 变量变更日志详情。
 * <p>
 * 对应事件类型 {@code VAR_CHANGE}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VarChangeDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 变量旧值
     */
    private String oldValue;

    /**
     * 变量新值
     */
    private String newValue;

    /**
     * 变量作用域路径。
     */
    private String scopePath;

    /**
     * 变量来源。
     */
    private String varSource;

    /**
     * 变量路径。
     */
    private String varPath;

    /**
     * 变更类型。
     */
    private String changeType;

    /**
     * 写入方类型。
     */
    private String writerType;
}
