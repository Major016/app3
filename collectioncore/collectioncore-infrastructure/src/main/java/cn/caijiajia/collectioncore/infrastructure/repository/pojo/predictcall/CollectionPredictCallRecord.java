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
@Table(name="collection_predict_call_record")
public class CollectionPredictCallRecord {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     *批次号
     */
    private String batchNo;

    /**
     * 内部系统电话流水号
     */
    private String uuid;

    /**
     * 联系人号码ID
     */
    private Long contId;

    /**
     * uid
     */
    private String uid;

    /**
     * 客户号
     */
    private String custNo;

    /**
     * 联系人姓名
     */
    private String name;

    /**
     * 联系人电话号码
     */
    private String phone;

    /**
     * 联系人关系
     */
    private String relationship;

    /**
     * 活动标识，即规则码
     */
    private String ruleCode;

    /**
     * 电话外呼状态，T:推送成功,P:PTP停催,C:还款停催,M:手工停催,S:客户停呼或号码停呼,E:推送异常,F:停催失败
     */
    private String status;

    /**
     *创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
