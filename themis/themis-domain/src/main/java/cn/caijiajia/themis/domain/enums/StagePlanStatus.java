package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * StagePlanStatus
 *
 * @Author dengyuanshuai
 * @Description 分期计划状态
 * @Date 2023 /9/18
 */
@Getter
public enum StagePlanStatus {
    /**
     * U law stage plan status.
     */
// 分期计划状态:U-未到期、O-已逾期、C-已代偿、S-已还款、X-未到期还款、A-退货结清、R-已退汇、E-已售
    U("U","未到期"),
    /**
     * O law stage plan status.
     */
    O("O","已逾期"),
    /**
     * C law stage plan status.
     */
    C("C","已代偿"),
    /**
     * S law stage plan status.
     */
    S("S","已还款"),
    /**
     * X law stage plan status.
     */
    X("X","未到期还款"),
    /**
     * A law stage plan status.
     */
    A("A","退货结清"),
    /**
     * R law stage plan status.
     */
    R("R","已退汇"),
    /**
     * E law stage plan status.
     */
    E("E","已售")
    ;

    private final String code;
    private final String desc;

    StagePlanStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Get by name law stage plan status.
     *
     * @param name the name
     * @return the law stage plan status
     */
    public static StagePlanStatus getByName(String name){
        for (StagePlanStatus value : StagePlanStatus.values()) {
            if (value.name().equals(name)){
                return value ;
            }
        }
        return null;
    }
}
