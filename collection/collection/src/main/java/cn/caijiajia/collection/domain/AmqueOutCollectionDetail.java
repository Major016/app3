package cn.caijiajia.collection.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * amque分案队列表实体类
 *
 * @author luoxun
 * @since 2020-11-23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "amque_out_collection_detail")
@ToString
public class AmqueOutCollectionDetail implements Serializable {

    /**
     * 自动编号
     */
    @Id
    @Column(name = "id")
    private Long id;
    private Date enterDate;
    private Date excludeOptTime;
    private String isLongTerm;
    private Long caseId;
    private Long queueId;
    private Long excludeUserId;
    private Long custId;
    private Long initSegmentId;
    private Long operator;
    private Long taskOptStatus;
    private Long enterDateNum;
    private Long templateId;
    private Long lastBindDateNum;
    private Long priority;
    private Long flowId;
    private String taskGroupCode;
    private Long collectionSetId;
    private Long reviewQueueId;
    private Long reviewOperatorId;
    private Integer nfDays;
    private Integer necDays;
    private Integer npDays;
    private Integer curBpTimes;
    private Long taskCreateTypeId;
    private String generateStatus;
    private Integer version;
    private Date createdAt;
    private Date updatedAt;
}