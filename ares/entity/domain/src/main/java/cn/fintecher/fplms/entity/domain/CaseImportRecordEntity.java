package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.util.Date;

/**
 * 案件导入转人工流水表
 * @Author: duanfeiyang
 * @Date: 2022年03月18日10:56:52
 */
@Data
@Entity
@Table(name = "plc_case_import_record")
@org.hibernate.annotations.Table(appliesTo = "plc_case_import_record",comment = "案件导入转人工流水表")
@DynamicInsert
@DynamicUpdate
public class CaseImportRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("场景")
    @Column(name = "scene", columnDefinition = "varchar(64) COMMENT '张晶'")
    private String scene;

    @ApiModelProperty("场景透传数据")
    @Column(name = "scene_info", columnDefinition = "varchar(1024) COMMENT '场景透传数据'")
    private String sceneInfo;

    @ApiModelProperty("biz_no")
    @Column(name = "biz_no", columnDefinition = "varchar(64) COMMENT '业务流水号'")
    private String bizNo;

    @ApiModelProperty("客户号")
    @Column(name = "case_number", columnDefinition = "varchar(64) COMMENT '客户号'")
    private String caseNumber;

    @ApiModelProperty("uid")
    @Column(name = "uid", columnDefinition = "varchar(64) COMMENT 'uid'")
    private String uid;

    @ApiModelProperty("批次号")
    @Column(name = "batch_no", columnDefinition = "varchar(32) COMMENT '批次号'")
    private String batchNo;

    @ApiModelProperty("规则码Code")
    @Column(name = "rule_code", columnDefinition = "varchar(128) COMMENT '规则码Code'")
    private String ruleCode;

    /*@ApiModelProperty("供应商码值")
    @Column(name = "ai_supplier_code", columnDefinition = "varchar(64) COMMENT '供应商码值'")
    private String aiSupplierCode;*/

    @ApiModelProperty("转人工状态")
    @Column(name = "transfer_status", columnDefinition = "转人工状态\\nINIT=初始化\\nFAILED=失败\\nSUCCESS=成功")
    private String transferStatus;

    @ApiModelProperty("转人工结果信息")
    @Column(name = "transfer_content" ,columnDefinition = "varchar(128) comment '转人工结果信息'")
    private String transferContent;

    @ApiModelProperty("转人工成功的指旺经办账号id")
    @Column(name = "transfer_user_id" ,columnDefinition = "bigint(20) comment '转人工成功的指旺经办账号id'")
    private Long transferUserId;

    @ApiModelProperty("转人工成功时间")
    @Column(name = "transfer_time" ,columnDefinition = "datetime comment '转人工成功时间'")
    private Date transferTime;

    @ApiModelProperty("备注")
    @Column(name = "remark" ,columnDefinition = "varchar(255) comment '备注'")
    private String remark;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
