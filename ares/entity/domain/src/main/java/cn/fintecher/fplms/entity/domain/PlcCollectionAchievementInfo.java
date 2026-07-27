package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * PlcCollectionAchievementInfo
 * @Author qiumingli
 */
@Data
@Entity
@Table(name = "plc_collection_achievement_info")
@org.hibernate.annotations.Table(appliesTo = "plc_collection_achievement_info",comment = "当日催收达成表")
public class PlcCollectionAchievementInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "客户号")
    @JoinColumn(columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
