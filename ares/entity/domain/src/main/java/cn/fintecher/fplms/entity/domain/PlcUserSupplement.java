package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.SupplementStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_user_supplement")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@org.hibernate.annotations.Table(appliesTo = "plc_user_supplement",comment = "常量配置")
public class PlcUserSupplement implements Serializable {
    //序列化版本号
    private static final long serialVersionUID = -10817816210L;

    /**
    * 主键
    */
    @ApiModelProperty("主键")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
    * 客户号
    */
    @ApiModelProperty("客户号")
    private String caseNumber;
    /**
    * 事项：减免、投诉、管制、对公还款
    */
    @ApiModelProperty("事项：减免、投诉、管制、对公还款")
    private String matter;
    /**
    * 流水号
    */
    @ApiModelProperty("流水号")
    private String bizSerial;
    /**
    * 手机号
    */
    @ApiModelProperty("手机号")
    private String mobile;
    /**
    * 号码关系：本人、紧急联系人、一般联系人
    */
    @ApiModelProperty("号码关系：本人、紧急联系人、一般联系人")
    private String contactRelation;
    /**
    * 提交时间
    */
    @ApiModelProperty("提交时间")
    private Date submitTime;
    /**
    * 状态：SEND：发送，SUBMIT 提交。
    */
    @ApiModelProperty("状态：SEND：发送，SUBMIT 提交。")
    @Enumerated(EnumType.STRING)
    private SupplementStatus status;
    /**
    * 发送者id
    */
    @ApiModelProperty("发送者id")
    private Long sendUserId;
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
