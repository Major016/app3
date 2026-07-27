package cn.caijiajia.collection.constant.repair;

import com.google.common.collect.ImmutableMap;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @author xun.wang
 * @description DetailRepairStatusEnum
 * @date 2021/3/10 上午11:09
 */
@Getter
@AllArgsConstructor
public enum DetailRepairStatusEnum {
    PENDING("待修复"),
    SUCCESS("可以外呼"),
    FAIL("不可外呼");

    public static final Map<String,String> repairStatusMapping= ImmutableMap.of("RPS001",FAIL.name(),"RPS002",SUCCESS.name());

    private final String desc;

    public static String findDesc(String code){
        for(DetailRepairStatusEnum rs:values()){
            if(StringUtils.equals(rs.name(),code)){
                return rs.getDesc();
            }
        }
        return null;
    }
}
