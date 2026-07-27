package cn.caijiajia.collection.amque.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * (TOperationLogExt)实体类
 *
 * @author makejava
 * @since 2020-09-27 15:31:22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "f_pass_through_data")
public class FPassThroughData implements Serializable {

    /**
     * 自增编号
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 催收记录编号
     */

    @Column(name = "operation_id")
    private Long operationId;

    /**
     * 外呼唯一编号
     */

    @Column(name = "call_id")
    private String callId;

    /**
     * 外呼设备编号
     */

    @Column(name = "device_id")
    private String deviceId;

    /**
     * 被叫
     */

    @Column(name = "called")
    private String called;

    /**
     * 客户号
     */

    @Column(name = "cus_no")
    private String cusNo;

    /**
     * 客户姓名
     */

    @Column(name = "name")
    private String name;

    /**
     * 客户当前逾期天数
     */

    @Column(name = "overdue_days")
    private Integer overdueDays;

    /**
     * 操作人id
     */

    @Column(name = "operator_id")
    private Long operatorId;

    /**
     * 操作人姓名
     */

    @Column(name = "operator_name")
    private String operatorName;

    /**
     * 操作人所属行政组名称
     */

    @Column(name = "admin_group_name")
    private String adminGroupName;

    /**
     * 坐席号
     */

    @Column(name = "seat_no")
    private String seatNo;

    /**
     * 客户所属客群代码
     */

    @Column(name = "segment_code")
    private String segmentCode;

    /**
     * 客户所属客群名称
     */

    @Column(name = "segment_name")
    private String segmentName;

    /**
     * 客户此通外呼电话外呼时所处队列代码
     */

    @Column(name = "queue_code")
    private String queueCode;

    /**
     * 客户此通外呼电话外呼时所处队列名称
     */

    @Column(name = "queue_name")
    private String queueName;

    /**
     * 创建时间
     */

    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 更新时间
     */

    @Column(name = "updated_at")
    private Date updatedAt;


}