package cn.caijiajia.collectionchannel.application.util;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import org.apache.commons.lang3.StringUtils;

import java.util.UUID;

/**
 * MydcUtil
 *
 */
public class MydcUtil {
    // private constructor
    private MydcUtil() {}

    /**
     * 江苏银行-蚂蚁channel
     */
    public static final String ZHX_CHANNEL = "RD_JSYH";

    /**
     * 订单状态是否为逾期
     *
     * @param orderStatus orderStatus
     * @return boolean
     */
    public static boolean isExceedLoanPlan(String orderStatus) {
        if (StringUtils.isBlank(orderStatus)) {
            return false;
        }

        return StageOrderStatus.EXCEED.name().equals(orderStatus) ||
                StageOrderStatus.WRITING_OFF.name().equals(orderStatus) ||
                StageOrderStatus.WRITE_OFF.name().equals(orderStatus);
    }

    /**
     * 订单状态是否为在贷
     *
     * @param orderStatus orderStatus
     * @return boolean
     */
    public static boolean isActiveLoanPlan(String orderStatus) {
        if (StringUtils.isBlank(orderStatus)) {
            return false;
        }

        return StageOrderStatus.CREATED.name().equals(orderStatus) ||
                StageOrderStatus.INVESTED.name().equals(orderStatus) ||
                StageOrderStatus.THIRD_PAYING.name().equals(orderStatus) ||
                StageOrderStatus.LENDING.name().equals(orderStatus) ||
                StageOrderStatus.EXCEED.name().equals(orderStatus) ||
                StageOrderStatus.WRITING_OFF.name().equals(orderStatus) ||
                StageOrderStatus.WRITE_OFF.name().equals(orderStatus);
    }

    public static String getDeductNo() {
        return UUID.randomUUID().toString().replace("-","");
    }
}
