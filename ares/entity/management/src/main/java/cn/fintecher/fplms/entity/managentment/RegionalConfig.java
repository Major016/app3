package cn.fintecher.fplms.entity.managentment;


import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_regional_config")
@org.hibernate.annotations.Table(appliesTo = "plc_regional_config",comment = "地区配置表")
@ApiModel(value = "RegionalConfig", description = "地区配置表")
public class RegionalConfig extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @Column(columnDefinition = "varchar(128) comment '大区名称'")
    private String areaName;

    @Column(columnDefinition = "varchar(32) comment '大区code'")
    private String areaCode;

    @Column(columnDefinition = "varchar(1000) comment '地区名称'")
    private String cityName;

    @Column(columnDefinition = "varchar(32) comment '修改人姓名'")
    private String  updateName;

    @Column(columnDefinition = "bigint(32) comment '修改人id'")
    private Long  updateId;

    //修改时间
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updateTime;

}
