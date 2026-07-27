package cn.caijiajia.collection.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
@Table(name = "t_collection_push_fail_log")
public class TCollectionPushFailLog implements Serializable {

    /**
     * 自动编号
     */
    @Id
    @Column(name = "id")
    private Long id;
    private Long batNo;
    private Long caseId;
    private String custNo;
    private Long queueId;
    private String orderNo;
    private String bussAction;
    private String supplierCode;
    private String failReason;
    private Date createdAt;
    private Date updatedAt;
}