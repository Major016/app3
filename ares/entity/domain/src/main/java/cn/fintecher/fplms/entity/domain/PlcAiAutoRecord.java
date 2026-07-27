package cn.fintecher.fplms.entity.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author ai自动小结记录表
 */
@Data
@Entity
@Table(name = "plc_ai_auto_record")
@org.hibernate.annotations.Table(appliesTo = "plc_ai_auto_record",comment = "ai自动小结记录表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PlcAiAutoRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("电话流水ID，内部业务主键")
    @Column(columnDefinition = "bigint(20) comment '电话流水ID，内部业务主键'")
    private String callId;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty("联系电话")
    @Column(columnDefinition = "varchar(64) comment '联系电话'")
    private String targetPhone;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'", updatable = false,insertable = false)
    private Date createdAt;

    @ApiModelProperty("操作时间")
    @Column(columnDefinition = "datetime comment '操作时间'")
    private Date operatorTime;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'" , updatable = false,insertable = false)
    private Date updatedAt;

    @ApiModelProperty("ai小结")
    @Column(columnDefinition = "varchar(30) comment 'ai小结'")
    private String summary;

    @ApiModelProperty("沟通结果")
    @Column(columnDefinition = "varchar(30) comment '沟通结果'")
    private String communicateResult;
}
