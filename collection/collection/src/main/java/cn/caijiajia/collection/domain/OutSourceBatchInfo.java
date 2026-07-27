package cn.caijiajia.collection.domain;

import java.util.Date;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
 
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
 
/**
 * 委外数据表(OutSourceBatchInfo)实体类
 *
 * @author makejava
 * @since 2020-10-09 14:23:56
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "out_source_batch_info")
public class OutSourceBatchInfo implements Serializable {
 
    /**
    * 自动编号
    */
    @Id     
    @Column(name = "id")
    private Long id;
     
    /**
    * 催收委外批次主键id
    */
         
    @Column(name = "t_out_source_batch_id")
    private Long tOutSourceBatchId;
     
    /**
    * 批次号
    */
         
    @Column(name = "batch_code")
    private String batchCode;
     
    /**
    * 状态
    */
         
    @Column(name = "status")
    private String status;
     
    /**
    * 数量
    */
         
    @Column(name = "count")
    private Integer count;
     
    /**
    * 同步成功数
    */
         
    @Column(name = "num_success")
    private Integer numSuccess;
     
    /**
    * 失败原因
    */
         
    @Column(name = "failure_reason")
    private String failureReason;
     
    /**
    * 委外批次创建时间
    */
         
    @Column(name = "batch_created_at")
    private Date batchCreatedAt;
     
    /**
    * 委外机构id
    */
         
    @Column(name = "unit_id")
    private Long unitId;
     
    /**
    * 委外时间
    */
         
    @Column(name = "send_time")
    private Date sendTime;
     
    /**
    * 软删除标识(0：未删除；1：已删除)
    */
         
    @Column(name = "deleted_flag")
    private Integer deletedFlag;
     
    /**
    * 创建者
    */
         
    @Column(name = "created_by")
    private String createdBy;
     
    /**
    * 修改者
    */
         
    @Column(name = "updated_by")
    private String updatedBy;
     
    /**
    * 删除者
    */
         
    @Column(name = "deleted_by")
    private String deletedBy;
     
    /**
    * 创建时间
    */
         
    @Column(name = "created_at")
    private Date createdAt;
     
    /**
    * 修改时间
    */
         
    @Column(name = "updated_at")
    private Date updatedAt;
     
    /**
    * 删除时间
    */
         
    @Column(name = "deleted_at")
    private Date deletedAt;
     
    /**
    * 手别
    */
         
    @Column(name = "batch_count")
    private Integer batchCount;
     
    /**
    * 逾期+未来金额
    */
         
    @Column(name = "all_exceed_amount")
    private Long allExceedAmount;
     
    /**
    * 逾期金额
    */
         
    @Column(name = "exceed_amount")
    private Long exceedAmount;
     
    /**
    * 最近补传时间
    */
         
    @Column(name = "last_repost_time")
    private Date lastRepostTime;
     
 
}