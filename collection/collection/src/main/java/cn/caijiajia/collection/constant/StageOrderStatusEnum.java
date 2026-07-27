package cn.caijiajia.collection.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.EnumUtils;

/**
 * 枚举类型-分期订单状态
 * @link http://gitlab.sit.caijj.net/yanfayibu/server-loancore/loan/blob/master/loan/src/main/java/cn/caijiajia/loan/constant/StageOrderStatus.java
 */
@Getter
@AllArgsConstructor
public enum StageOrderStatusEnum {

	CREATED(0, "CREATED", "放款中(CREATED)"),
	THIRD_PAYING(1, "THIRD_PAYING", "放款中(THIRD_PAYING)"),
	INVESTED(2, "INVESTED", "放款中(INVESTED)"),
	LENDING(3, "LENDING", "还款中"),
	LEND_FAIL(4, "LEND_FAIL", "放款失败"),
	PAY_OFF(5, "PAY_OFF", "已还清"),
	EXCEED(7, "EXCEED", "逾期%d天"),
	LOAN_DENIED(8, "LOAN_DENIED", "借款失败"),
	CANCELLED(9, "CANCELLED", "借款取消"),
	WRITING_OFF(10, "WRITING_OFF", "核销处理中"),
	WRITE_OFF(11, "WRITE_OFF", "核销"),
	SOLD(12, "SOLD", "出让");

    private int code; // 系统间交换值
    private String value; // 后端库表保存值
    private String label; // 前端显示文案

    public static final String SEPARATOR = "|";

	public static StageOrderStatusEnum fromCode(final int code) {
		for (StageOrderStatusEnum each : StageOrderStatusEnum.values()) {
			if (each.code == code) {
				return each;
			}
		}

		return null;
	}

	public static StageOrderStatusEnum fromLable(final String label) {
		for (StageOrderStatusEnum each : StageOrderStatusEnum.values()) {
			if (each.label.equals(label)) {
				return each;
			}
		}

		return null;
	}

	public static StageOrderStatusEnum fromValue(final String value) {
		return EnumUtils.getEnum(StageOrderStatusEnum.class, value);
	}


	public static String getTransLabel(String value, Integer exceedDay) {
		StageOrderStatusEnum statusEnum = fromValue(value);

		if (statusEnum == null) {
			return "N/A";
		}

		if (EXCEED.equals(statusEnum)) {
			if (exceedDay == null) {
				return EXCEED.getLabel();
			}

			return String.format(EXCEED.getLabel(), exceedDay);
		}

		return statusEnum.getLabel();
	}
}
