package cn.caijiajia.collection.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 枚举类型-贷款产品类型
 * @link http://wiki.caijj.net/pages/viewpage.action?pageId=62850063
 * 注意：使用产品类型去核心账务查询订单信息时，需要使用本枚举值的value值进行查询
 */
@Getter
@AllArgsConstructor
public enum LoanProductTypeEnum {

	FQHK(0, "BALANCE_TRANSFER", "NULL", "分期还款"),
	SJSH(1, "NULL", "ANY_REPAY", "随借随还"),
	XHJ(2, "NULL", "XIANG_HUAN_JI", "享换机"),
	WYYX(3, "NULL", "CT_NET_EASE", "网易严选"),
	XJD(4, "CASH", "NULL", "现金贷"),
	XJD_LIGHT(5, "TT_CASH", "NULL", "现金贷(轻资产)"),
	DL(6, "TRAFFIC_TRANSFER", "NULL", "导流"),
	DED(7, "HUGE_LOAN", "HUGE_LOAN", "大额贷"),
	JXD(8, "NULL", "JXD", "急现贷"),
	JXD_API(8, "NULL", "JXD_API", "急现贷-API"),
	HXH_SCZF(9, "NULL", "STORE_PAY", "还享花商城支付"),
	HXH_XYZF(10, "NULL", "FLASH_PAY", "还享花信用支付"),
	XDHX(11, "FOCUS_LOAN_CORE", "NULL", "小贷核心");

    private int code; // 系统间交换值
	private String businessType; // 交易类型
    private String product; // 后端库表保存值
    private String label; // 前端显示文案

	public static LoanProductTypeEnum fromCode(final int code) {
		for (LoanProductTypeEnum each : LoanProductTypeEnum.values()) {
			if (each.code == code) {
				return each;
			}
		}

		return null;
	}

	public static LoanProductTypeEnum fromLabel(final String label) {
		for (LoanProductTypeEnum each : LoanProductTypeEnum.values()) {
			if (each.label.equals(label)) {
				return each;
			}
		}

		return null;
	}

	public static LoanProductTypeEnum getTypeEnum(String businessType, String product) {
		if (product != null) {
			for (LoanProductTypeEnum each : LoanProductTypeEnum.values()) {
				if (product.equals(each.product)) {
					return each;
				}
			}
		}

		if (businessType != null && product == null) {
			for (LoanProductTypeEnum each : LoanProductTypeEnum.values()) {
				if (businessType.equals(each.businessType)) {
					return each;
				}
			}
		}

		return null;
	}

	public static LoanProductTypeEnum fromProduct(final String product) {
		for (LoanProductTypeEnum each : LoanProductTypeEnum.values()) {
			if (each.product.equals(product)) {
				return each;
			}
		}

		return null;
	}


}
