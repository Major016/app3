package cn.caijiajia.textengine.chat.graph.admin.parse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随路参数定义。
 * <p>
 * 对应 FlowStatisticType.VENDOR_PARAM 列表中的元素。
 * 记录流程入口定义的随路参数（vendorParam）信息。
 *
 * @author wuyongle
 * @date 2026-05-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendorParamDefinition {

    /**
     * 参数名。
     */
    private String name;

    /**
     * 参数描述。
     */
    private String desc;

    /**
     * 数据类型。
     */
    private String type;
}
