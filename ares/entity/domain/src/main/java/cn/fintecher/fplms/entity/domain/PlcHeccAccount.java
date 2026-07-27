package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * PlcHeccAccount
 * @Author wangtianqi
 * @Date 2025/7/7 13:29
 * @Desc
 */
@Data
@Entity
@Table(name ="plc_hecc_account")
@org.hibernate.annotations.Table(appliesTo = "plc_hecc_account",comment = "hecc账号表")
public class PlcHeccAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "坐席号")
    @Column(columnDefinition = "varchar(64) comment '坐席号'")
    private String agentId;

    @ApiModelProperty(value = "分机号")
    @Column(columnDefinition = "varchar(64) comment '分机号'")
    private String agentExt;

    @ApiModelProperty(value = "话务商")
    @Column(columnDefinition = "varchar(32) comment '话务商'")
    private String telService;

    @ApiModelProperty(value = "是否占用  0：未占用；1：已占用")
    @JoinColumn(columnDefinition = "int(1) comment '是否占用  0：未占用；1：已占用'")
    private int isUse;
}


