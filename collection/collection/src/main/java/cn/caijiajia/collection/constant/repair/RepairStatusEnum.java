package cn.caijiajia.collection.constant.repair;

import com.google.common.collect.ImmutableMap;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author xun.wang
 * @description RepairStatusEnum
 * @date 2021/3/10 上午11:04
 */
@Getter
@AllArgsConstructor
public enum RepairStatusEnum {


    PENDING("待修复"),
    PROCESS("修复中"),
    DONE("已修复"),
    FAIL("修复失败"),
    RECYCLING("已回收");

    public static final Map<String,RepairStatusEnum> statusMapping=ImmutableMap.of("RPBS001",PENDING,"RPBS002",PROCESS,"RPBS003",DONE,"RPBS004",FAIL);


    private final String desc;

}
