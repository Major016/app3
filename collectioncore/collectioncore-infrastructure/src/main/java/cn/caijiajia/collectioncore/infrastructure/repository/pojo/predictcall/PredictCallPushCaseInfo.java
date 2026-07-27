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
@Table(name="predict_call_push_case_info")
public class PredictCallPushCaseInfo {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;


    /**
     * 客户号
     */
    private String customerNo;

    /**
     * uid
     */
    private String uid;

    /**
     * 规则码
     */
    private String ruleCode;

    /**
     * 号码类型
     */
    private String contactType;
    /**
     * 电话号码
     */
    private String phone;

    /**
     * 联系人id
     */
    private Long contId;

    /**
     * 策略code
     */
    private String strategyCode;

    /**
     * 策略名称
     */
    private String strategyName;

    /**
     * 轮次号
     */
    private Integer roundNumber;
    /**
     * 推送时间
     */
    private Date pushTime;

    /**
     * 状态
     */
    private String status;

    /**
     * 失败原因
     */
    private String failMsg;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 排序号
     */
    private String sortNumber;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     *创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
    //城市
    private String city;
    //活动切分标识
    private String activeFlag;
}
