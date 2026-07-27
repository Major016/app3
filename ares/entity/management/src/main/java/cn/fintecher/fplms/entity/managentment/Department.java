package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 09:37
 * @Description: 机构实体
 */
@Data
@Entity
@Table(name = "plc_department")
@JsonIgnoreProperties(value = { "hibernateLazyInitializer"})
@org.hibernate.annotations.Table(appliesTo = "plc_department",comment = "机构表")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;


    @ApiModelProperty("机构名称")
    @Column(columnDefinition = "varchar(100) comment '机构名称'")
    private String deptName;

    @ApiModelProperty("机构类型 电催 外访  委外 停催 欺诈 ")
    @Column(columnDefinition = "varchar(50) comment '机构类型'")
    @Enumerated(EnumType.STRING)
    private DepartmentType deptType;

    @ApiModelProperty("机构code码 用于数据权限访问")
    @Column(columnDefinition = "varchar(100) comment '机构code码'")
    private String deptCode;

    @ApiModelProperty("机构状态")
    @Column(columnDefinition = "varchar(50) comment '机构状态'")
    @Enumerated(EnumType.STRING)
    private CommonState deptStatus;

    @ApiModelProperty("描述")
    @Column(columnDefinition = "varchar(500) comment '描述'")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @NotFound(action= NotFoundAction.IGNORE)
    @ApiModelProperty(notes = "父机构的id")
    private Department parent;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("操作人代号")
    @Column(columnDefinition = "varchar(30) comment '操作人代号'")
    private String operatorCode;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;


    /**
     * 机构负责人用户名
     */
    @Column(columnDefinition = "varchar(100) comment '机构负责人用户名'")
    private String deptOwnerUserName;

    /**
     * 机构负责人姓名
     */
    @Column(columnDefinition = "varchar(100) comment '机构负责人姓名'")
    private String deptOwnerRealName;
}
