package cn.caijiajia.collection.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/3/16
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class FeatureKeyConf {
    //输入项缓存开关，默认不开启
    private Integer featureKeyQueueNameRedisSwitch = 0;
    //输入项缓存时间，单位小时,默认1小时
    private Long featureKeyQueueNameRedisExpireTime = 1L;
    /**
     * ai转人工案量
     */
    // 输入项缓存开关，默认不开启
    private Integer featureKeyAiToManCntRedisSwitch = 0;
    // 输入项缓存时间，单位秒,默认30s
    private Integer featureKeyAiToManCntRedisExpireTime = 30;
    /**
     * 减免已用额度
     */
    // 输入项缓存开关，默认不开启
    private Integer featureKeyReductionAmtSumRedisSwitch = 0;
    // 输入项缓存时间，单位秒,默认30s
    private Integer featureKeyReductionAmtSumExpireTime = 30;
    /**
     * 当日工作手机发送的短信计费
     */
    // 输入项缓存开关，默认不开启
    private Integer featureKeyWorkPhoneSmsCntRedisSwitch = 0;
    // 输入项缓存时间，单位秒,默认120s
    private Integer featureKeyWorkPhoneSmsCntExpireTime = 120;
}
