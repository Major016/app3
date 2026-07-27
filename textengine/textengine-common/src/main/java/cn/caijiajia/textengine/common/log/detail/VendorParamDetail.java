package cn.caijiajia.textengine.common.log.detail;

/**
 * 随路参数赋值日志详情。
 * <p>
 * 对应事件类型 {@code VENDOR_PARAM}。无特定参数，
 * 具体赋值内容由紧随的 VAR_CHANGE（scope=vendorParam）记录。
 *
 * @author AI
 * @since 2026-05-14
 */
public class VendorParamDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;
}
