package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @Author: chenyuhu
 * @Date: 2021/6/5 16:08
 * @Description:
 */
@Data
@Entity
@Table(name ="plc_case_error_record")
@org.hibernate.annotations.Table(appliesTo = "plc_case_error_record",comment = "分案错误数据")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaseErrorRecord extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(64) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty("规则码Code")
    @Column(columnDefinition = "varchar(64) comment '规则码code'")
    private String ruleCode;

    @ApiModelProperty("分案任务ID")
    @Column(columnDefinition = "bigint(20) comment '分案任务ID'")
    private Long taskId;

}
