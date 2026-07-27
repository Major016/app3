package cn.fintecher.fplms.entity.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "plc_cust_snapshot_tags")
public class PlcCustSnapshotTags implements Serializable {

    private static final long serialVersionUID = -9068189449794033300L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @Column(name = "uid",  columnDefinition = "varchar(50) comment 'uid'")
    private String uid;

    @Column(name = "batch_no",  columnDefinition = "varchar(50) comment '批次号'")
    private String batchNo;

    @Column(name = "customer_no",  columnDefinition = "varchar(45) comment '客户号'")
    private String customerNo;

    @Column(name = "cust_tags",  columnDefinition = "text comment '客户标签'")
    private String custTags;

    @Column(name = "created_by",  columnDefinition = "varchar(50) comment '创建者'")
    private String createdBy;

    @Column(name = "updated_by",  columnDefinition = "varchar(50) comment '修改者'")
    private String updatedBy;

    @Column(name = "created_at",  columnDefinition = "timestamp comment '创建时间'")
    private Date createdAt;

    @Column(name = "updated_at",  columnDefinition = "timestamp comment '修改时间'")
    private Date updatedAt;

}


