package cn.caijiajia.collection.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum OutSourceBatchStatusEnum {

    /**
     * 委外中
     */
    OUTSOURCING(470L),

    /**
     * 已收回
     */
    WITHDRAW(471L),

    /**
     * 已结算
     */
    SETTLED(472L),

    /**
     * 已撤销
     */
    CANCELED(473L);

    private Long sysCodeId;

}
