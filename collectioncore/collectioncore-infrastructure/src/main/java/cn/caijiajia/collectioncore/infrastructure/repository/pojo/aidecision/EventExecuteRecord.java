package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 事件执行明细
 *
 * @author admin
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "event_execute_record")
public class EventExecuteRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 事件平台
     * 默认值：''
     */
    @Column(name = "event_id")
    @ApiModelProperty("事件平台")
    private String eventId;

    /**
     * 用户ID
     * 默认值：''
     */
    @Column(name = "uid")
    @ApiModelProperty("用户ID")
    private String uid;


    /**
     * 客户号
     * 默认值：''
     */
    @Column(name = "customer_no")
    @ApiModelProperty("客户号")
    private String customerNo;


    /**
     * 事件类型
     * 默认值：''
     */
    @Column(name = "event_type")
    @ApiModelProperty("事件类型")
    private String eventType;


    @Column(name = "event_json")
    @ApiModelProperty("事件参数")
    private String eventJson;


    /**
     * 事件发生时间
     */
    @Column(name = "event_time")
    private String eventTime;


    @Column(name = "result_json")
    @ApiModelProperty("调用onEvent参数")
    private String resultJson;

    /**
     * 执行状态：EXECUTE / SUCCESS / FAILED / TIMEOUT
     * 默认值：''
     */
    @Column(name = "execute_status")
    @ApiModelProperty("执行状态：EXECUTE / SUCCESS / FAILED / TIMEOUT / IGNORE")
    private String executeStatus;


    /**
     * 创建人
     * 默认值：'SYS'
     */
    @Column(name = "created_by")
    @ApiModelProperty("创建人")
    private String createdBy;

    /**
     * 更新人
     * 默认值：'SYS'
     */
    @Column(name = "updated_by")
    @ApiModelProperty("更新人")
    private String updatedBy;

    @Column(name = "created_at")
    @ApiModelProperty("创建时间")
    private Date createdAt;

    @Column(name = "updated_at")
    @ApiModelProperty("更新时间")
    private Date updatedAt;

}
