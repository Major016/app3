package cn.caijiajia.textengine.chat.graph.engine.context.node;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 单个收集参数的状态。
 * <p>
 * 记录参数收集过程中每个参数的名称、描述、类型、是否必填、
 * 当前状态（FILLED/MISSING）、已收集的值和对应的 slot 变量名。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollectedParam {

    /** 参数名 */
    private String name;

    /** 描述 */
    private String desc;

    /** 数据类型 */
    private String type;

    /** 是否必填 */
    private boolean required;

    /** 状态: FILLED / MISSING */
    private String status;

    /** 已收集到的值 */
    private Object value;

    /** 对应的 slot 变量名 */
    private String slotKey;
}
