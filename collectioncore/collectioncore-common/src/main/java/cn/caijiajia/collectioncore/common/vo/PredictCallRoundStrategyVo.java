package cn.caijiajia.collectioncore.common.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictCallRoundStrategyVo {

    /**
     * 过滤条件
     */
    private String condition;

    /**
     * 轮次号
     */
    private Integer roundNumber;

    /**
     * 推送时间
     */
    private String pushTime;

    /**
     * 联系人类型
     */
    private String contactType;

    private String city;

    private String activeFlag;
}
