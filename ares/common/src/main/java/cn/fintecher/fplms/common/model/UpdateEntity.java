package cn.fintecher.fplms.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.MappedSuperclass;
import java.util.Date;

/**
 * @author: qijigui
 * @Date: 2018-11-15 18:10
 * @Description:
 */
@Data
@MappedSuperclass
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class UpdateEntity extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("更新人")
    @Column(columnDefinition = "varchar(100) comment '更新人'")
    private String updateRealName;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    private Date updateTime;

    @ApiModelProperty("更新人Id")
    @Column(columnDefinition = "bigint(20) comment '更新人Id'")
    private Long updateUserId;

}
