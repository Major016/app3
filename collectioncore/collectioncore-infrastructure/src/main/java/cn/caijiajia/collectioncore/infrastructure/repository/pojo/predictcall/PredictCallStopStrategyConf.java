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
@Table(name="predict_call_stop_strategy_conf")
public class PredictCallStopStrategyConf {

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
     * 停呼策略code
     */
    private String stopStrategyCode;

    /**
     * 序号
     */
    private Integer serialNumber;

    /**
     * 电话码
     */
    private String phoneCode;

    /**
     * 停呼类型
     */
    private String stopType;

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
}
