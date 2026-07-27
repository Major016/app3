package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
* 赋强公证时间轴
* @TableName plc_notary_timeline
*/
@Data
@Entity
@Table( name ="plc_notary_timeline")
@org.hibernate.annotations.Table(appliesTo = "plc_notary_timeline",comment = "赋强公证信息表")
public class PlcNotaryTimeline implements Serializable {
    //序列化版本号
    private static final long serialVersionUID = -101999210L;

    /**
    * 主键id
    */
    @ApiModelProperty("主键id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
    * 业务流水号
    */
    @ApiModelProperty("业务流水号")
    private String businessNo;
    /**
    * 来源:shuhe,other
    */
    @ApiModelProperty("来源:shuhe,other")
    private String source;
    /**
    * 事件
    */
    @ApiModelProperty("事件")
    private String event;
    /**
    * 描述
    */
    @ApiModelProperty("描述")
    private String description;
    /**
    * 页面展示：yes 是，no 否
    */
    @ApiModelProperty("页面展示：yes 是，no 否")
    private String showPage;
    /**
    * 操作人ID
    */
    @ApiModelProperty("操作人ID")
    private Long operatorId;
    /**
    * 创建时间
    */
    @ApiModelProperty("创建时间")
    private Date createdAt;
    /**
    * 更新时间
    */
    @ApiModelProperty("更新时间")
    private Date updatedAt;


}
