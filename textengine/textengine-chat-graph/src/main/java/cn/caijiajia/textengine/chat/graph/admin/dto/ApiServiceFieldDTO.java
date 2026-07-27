package cn.caijiajia.textengine.chat.graph.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * API服务入参/出参字段定义。
 * <p>
 * 支持嵌套结构：
 * <ul>
 *   <li>{@code type=array} 时通过 {@link #items} 描述数组元素结构</li>
 *   <li>{@code type=object} 时通过 {@link #properties} 描述对象字段结构</li>
 * </ul>
 * <p>
 * 字段类型：string / number / boolean / array / object
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiServiceFieldDTO {

    /**
     * 参数名（camelCase格式）
     */
    private String name;

    /**
     * 字段类型：string / number / boolean / array / object
     */
    private String type;

    /**
     * 是否必传（仅input使用）
     */
    private Boolean required;

    /**
     * 字段描述（辅助LLM理解语义）
     */
    private String desc;

    /**
     * 数组元素结构定义（仅type=array时使用）
     * <p>
     * items本身是一个结构描述，包含type和properties：
     * <pre>
     * items:
     *   type: object
     *   properties:
     *     - name: orderNo
     *       type: string
     *       desc: 订单号
     * </pre>
     */
    private ApiServiceFieldItemsDTO items;

    /**
     * 对象字段结构定义（仅type=object时使用）
     */
    private List<ApiServiceFieldDTO> properties;

    /**
     * 数组元素结构描述。
     * <p>
     * 当字段 type=array 时，通过此对象描述数组内每个元素的结构。
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApiServiceFieldItemsDTO {

        /**
         * 元素类型（通常为object）
         */
        private String type;

        /**
         * 元素内部字段定义
         */
        private List<ApiServiceFieldDTO> properties;
    }
}
