package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.State;
import cn.fintecher.fplms.common.model.UpdateEntity;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;
import java.util.Set;

@Data
@Entity
@Table(name = "plc_reminder")
@org.hibernate.annotations.Table(appliesTo = "plc_reminder",comment = "催记表")
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("催记内容")
    @Column(columnDefinition = "varchar(100) comment '催记内容'")
    private String reminderContent;

    @ApiModelProperty("电话码")
    @Column(columnDefinition = "电话码")
    private String phoneCodeId;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("排序字段")
    @Column(columnDefinition = "bigint(20) comment '排序字段'")
    private Long orderId;

}
