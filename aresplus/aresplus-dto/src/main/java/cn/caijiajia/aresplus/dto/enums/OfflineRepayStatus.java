package cn.caijiajia.aresplus.dto.enums;

import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 线下还款预约-状态枚举
 *
 * @author shijianpeng
 */
@Getter
public enum OfflineRepayStatus {
    /**
     * 预约成功
     */
    INIT("INIT", "预约成功", new HashSet<>(Arrays.asList(ReserveStatusEnum.INIT.name(), ReserveStatusEnum.SYNC.name()))),
    /**
     * 预约处理中
     */
    MATCH("MATCH", "预约处理中", new HashSet<>(Collections.singletonList(ReserveStatusEnum.MATCH.name()))),
    /**
     * 还款成功
     */
    SUCCESS("SUCCESS", "还款成功", new HashSet<>(Collections.singletonList(ReserveStatusEnum.SUCCESS.name()))),
    /**
     * 还款失败
     */
    FAIL("FAIL", "还款失败", new HashSet<>(Collections.singletonList(ReserveStatusEnum.FAIL.name()))),
    /**
     * 预约失效
     */
    INVALID("INVALID", "预约失效", new HashSet<>(Collections.singletonList(ReserveStatusEnum.INVALID.name()))),
    ;

    /**
     * code
     */
    private final String code;
    /**
     * 描述
     */
    private final String desc;
    /**
     * 对应预约状态
     */
    private final Set<String> aoReserveStatus;

    OfflineRepayStatus(String code, String desc, Set<String> aoReserveStatus) {
        this.code = code;
        this.desc = desc;
        this.aoReserveStatus = aoReserveStatus;
    }

    /**
     * 根据账务平台的预约状态，获取线下还款状态
     *
     * @param aoReserveStatus aoReserveStatus
     * @return OfflineRepayStatus
     */
    public static OfflineRepayStatus getOfflineRepayStatusByAoReserveStatus(String aoReserveStatus) {
        for (OfflineRepayStatus value : values()) {
            if (value.getAoReserveStatus().contains(aoReserveStatus)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据code，获取账务平台的预约状态
     *
     * @param code code
     * @return Set<ReserveStatusEnum>
     */
    public static Set<String> getAoReserveStatusByCode(String code) {
        for (OfflineRepayStatus value : values()) {
            if (value.getCode().equals(code)) {
                return value.aoReserveStatus;
            }
        }
        return null;
    }
}