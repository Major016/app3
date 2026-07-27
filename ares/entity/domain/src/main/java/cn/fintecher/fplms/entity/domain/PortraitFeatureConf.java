package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * @author wdy
 * @date 2022-09-08
 */
@Entity
@Table(name = "portrait_feature_conf")
@org.hibernate.annotations.Table(appliesTo = "portrait_feature_conf",comment = "画像特征配置表")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PortraitFeatureConf {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty(value = "特征代码")
    private String featureKey;

    @ApiModelProperty(value = "特征名称")
    private String featureName;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "客户画像特征类型")
    private String featureType;

    @ApiModelProperty(value = "特征来源")
    private String featureSource;

    @ApiModelProperty(value = "特征说明")
    private String featureState;

    @ApiModelProperty(value = "渠道编码")
    private String tenantCode;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty(value = "特征场景")
    private String featureScene;

}
