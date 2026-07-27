package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户输入日志详情。
 * <p>
 * 对应事件类型 {@code USER_INPUT}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInputDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 用户输入文本。
     */
    private String userInput;
}
