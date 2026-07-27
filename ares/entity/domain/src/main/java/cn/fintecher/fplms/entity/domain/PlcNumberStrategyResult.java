package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.PhoneType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author 客户联系人信息
 */
@Data
@Entity
@Table(name = "plc_number_strategy_result")
@org.hibernate.annotations.Table(appliesTo = "plc_number_strategy_result", comment = "号码策略结果表")
public class PlcNumberStrategyResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("创建人")
    @Column(columnDefinition = "varchar(20) NOT NULL DEFAULT '' COMMENT '创建人'")
    private String createdBy;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber ;

    @Column(name = "social_relation",columnDefinition = "varchar(100) comment '社会关系（亲属)'")
    @ApiModelProperty(value = "社会关系（亲属)")
    private String socialRelation;

    @Column(name = "contact_relation",columnDefinition = "varchar(100) comment '号码关系：本人、紧急联系人、一般联系人'")
    @ApiModelProperty(value = "号码关系：本人、紧急联系人、一般联系人")
    private String contactRelation;

    @ApiModelProperty("操作人名称")
    @Column(columnDefinition = "varchar(30) comment '操作人名称'")
    private String operatorUserName;

    @ApiModelProperty("客户展示数量")
    @Column(name = "top_display_num", columnDefinition = "int(11) '客户展示最多三方联系人个数(输出空值或者0，代表客户所有联系人都不展示（本人除外）)")
    private Integer topDisplayNum;

    @Column(columnDefinition = "tinyint(4) DEFAULT NULL COMMENT '是否展示联系人信息(1 - 展示；0 - 不展示)")
    @ApiModelProperty(value = "是否展示联系人信息")
    private Integer cusDisplayFlg;

    @Column(columnDefinition = "bigint(20) DEFAULT NULL COMMENT '联系人表主键id'")
    @ApiModelProperty(value = "联系人表主键id")
    private Long contactId;

    @Column(columnDefinition = "decimal(18,6) DEFAULT '0.000000' COMMENT '排序分'")
    @ApiModelProperty(value = "排序分")
    private BigDecimal displayOrderScore;

    @Column(name = "relation_tag_flag",columnDefinition = "tinyint(4) DEFAULT NULL COMMENT '是否需要应用展示推荐度内容 输出”1“和”0“，1 - 展示；0 - 不展示'")
    @ApiModelProperty(value = "号码推荐度")
    private Integer relationTagFlag;

    @Column(columnDefinition = "varchar(500) DEFAULT NULL COMMENT '特征信息'")
    @ApiModelProperty(value = "特征信息")
    private String phoneFeatures;

    @ApiModelProperty(value = "是否允许外呼")
    @Column(columnDefinition = "tinyint(4) DEFAULT NULL COMMENT '是否允许外呼'")
    private Integer isAllowCall;

    @ApiModelProperty(value = "是否是本人")
    @Column(columnDefinition = "tinyint(4) DEFAULT NULL COMMENT '是否是本人(0-代表非本人,1-代表本人)")
    private Integer isSelf;

    @ApiModelProperty("请求策略时的流水号")
    @Column(columnDefinition = "varchar(100) DEFAULT NULL COMMENT '请求策略时的流水号'")
    private String bizSerial;

    @Column(columnDefinition = "varchar(20) DEFAULT NULL COMMENT '状态：success：成功,fail：失败,timeout，超时'")
    @ApiModelProperty(value = "状态")
    private String status;

    @Column(columnDefinition = "tinyint(4) DEFAULT NULL COMMENT '是否展示资信信息'")
    @ApiModelProperty(value = "是否展示资信信息")
    private Integer isShowCredit;

    @Column(columnDefinition = "text COMMENT '错误原因'")
    @ApiModelProperty(value = "错误原因")
    private String errorMsg;

    @Column(columnDefinition = "varchar(20) NOT NULL COMMENT '调用场景：cusScene工作台，multiCallScene一键多呼'")
    @ApiModelProperty(value = "调用场景")
    private String callScene;

    @Column(columnDefinition = "varchar(350) DEFAULT NULL COMMENT '用户ID'")
    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty("请求策略时的流水号前缀")
    @Column(columnDefinition = "varchar(100) DEFAULT NULL COMMENT '请求策略时的流水号前缀'")
    private String bizSerialPrefix;

    @ApiModelProperty("扩展字段")
    @Column(columnDefinition = "varchar(500) DEFAULT NULL COMMENT '扩展字段'")
    private String extendedFields;

}
