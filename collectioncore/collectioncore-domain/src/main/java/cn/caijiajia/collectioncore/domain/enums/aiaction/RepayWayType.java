package cn.caijiajia.collectioncore.domain.enums.aiaction;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * RepayWayType
 *
 * @author yaosongbing
 **/
@AllArgsConstructor
@Getter
public enum RepayWayType {

    /**
     * 自动批扣
     */
    AUTO_DEDUCT("(系统)自动批扣"),

    /**
     * 主动还款
     */
    MANUAL_REPAY("(用户)主动还款"),

    /**
     * 人工扣款
     */
    MANUAL_DEDUCT("人工扣款"),

    /**
     * 线下还款
     */
    AO_OFFLINE("(数禾对公)线下还款");



    private  final  String desc;

    /**
     * RepayWayType
     * @param name name
     * @return RepayWayType
     */
    public static RepayWayType ofByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (RepayWayType wayType : RepayWayType.values()) {
            if (StringUtils.equals(wayType.name(), name)) {
                return wayType;
            }
        }
        return null;
    }


}
