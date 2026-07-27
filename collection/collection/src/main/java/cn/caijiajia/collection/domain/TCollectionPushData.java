package cn.caijiajia.collection.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 委外待推送数据
 *
 * @author luoxun
 * @since 2020-11-23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "t_collection_push_data")
@ToString
public class TCollectionPushData implements Serializable {

    /**
     * 自动编号
     */
    @Id
    @Column(name = "id")
    private Long id;
    private String batNo;
    private Long caseId;
    private String custNo;
    private Long queueId;
    private String orderNo;
    private String bussAction;
    private String supplierCode;
    private Integer entrustDay;
    private String custName;
    private String custCertNo;
    private String custPhn;
    private String custBankcardName;
    private String custBankcardNo;
    private BigDecimal totalPenalty;
    private BigDecimal overdueAmount;
    private Integer overdueDays;
    private BigDecimal delegateAmount;
    private String cttPhn;
    private String cttName;
    private String rltCus;
    private String sendType;
    private Integer planDiscount;
    private String custParam;
    private Integer version;
    private BigDecimal m3Sorce;
    private String gender;
    private Integer maxMNum;
    private Integer overdueStage;
    private Integer totalStage;
    private Date longestExceedDate;
    private Date minCreatedDate;
    private String uid;
    private String pushStatus;
    private Date createdAt;
    private Date updatedAt;
}