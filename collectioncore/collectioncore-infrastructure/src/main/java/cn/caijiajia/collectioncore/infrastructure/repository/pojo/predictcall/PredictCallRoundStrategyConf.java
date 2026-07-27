package cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name="predict_call_round_strategy_conf")
public class PredictCallRoundStrategyConf {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     *策略code
     */
    private String strategyCode;

    /**
     * 轮次策略code
     */
    private String roundStrategyCode;

    /**
     * 轮次号
     */
    private Integer roundNumber;

    /**
     * 号码类型
     */
    private String contactType;

    /**
     * 过滤条件
     */
    private String condition;

    /**
     * 推送时间
     */
    private String pushTime;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     *创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 城市
     */
    public String city;

    /**
     * 活动切分标识：活动切分：Y, 活动不切分：N
     */
    public String activeFlag;
}
