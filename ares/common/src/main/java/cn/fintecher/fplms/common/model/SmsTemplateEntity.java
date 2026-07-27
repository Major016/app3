package cn.fintecher.fplms.common.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author
 * Created by ChenChang on 2017/10/8.
 */
@EqualsAndHashCode(callSuper = false)
@Data
@MappedSuperclass
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SmsTemplateEntity implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("创建时间")
    private Date timeCreated;

    @ApiModelProperty("创建人Id")
    private Long operatorId;

    @ApiModelProperty("创建人姓名")
    private String operatorRealName;

    @ApiModelProperty("修改人代号")
    private String updateName;

    @ApiModelProperty("修改人Id")
    private Long updateId;

    @ApiModelProperty("修改时间")
    private Date timeModified;

}
