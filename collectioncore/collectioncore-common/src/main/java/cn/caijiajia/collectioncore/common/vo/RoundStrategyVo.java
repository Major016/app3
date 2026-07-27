package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RoundStrategyVo {

    /**
     * 	轮次号
     */
    public Integer roundNumber;

    /**
     * 号码类型
     */
    public String contactType;

    /**
     * 过滤条件
     */
    public String condition;

    /**
     * 推送时间，格式：07:00
     */
    public String pushTime;
    /**
     * 城市
     */
    public String city;

    /**
     * 活动切分标识：活动切分：Y, 活动不切分：N
     */
    public String activeFlag;

}
