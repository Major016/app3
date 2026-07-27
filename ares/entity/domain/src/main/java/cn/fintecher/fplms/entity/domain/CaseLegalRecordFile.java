package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * @Auther: xiaqun
 * @Description: 诉讼案件记录附件实体
 * @Date: 15:40 2021/2/27
 */
@Data
@Entity
@Table(name = "plc_case_legal_record_file")
@org.hibernate.annotations.Table(appliesTo = "plc_case_legal_record_file",comment = "诉讼案件记录附件表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaseLegalRecordFile extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("诉讼案件id")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_legal_record_id", columnDefinition = "bigint(20) comment '诉讼案件id'")
    private CaseLegalRecord caseLegalRecord;

    @ApiModelProperty("案件id")
    @ManyToOne
    @JoinColumn(name = "case_id", columnDefinition = "bigint(20) comment '案件id'")
    private CaseInfo caseInfo;

    @Column(columnDefinition = "varchar(100) comment '附件名称'")
    @ApiModelProperty("附件名称")
    private String fileName;

    @Column(columnDefinition = "varchar(255) comment '附件备注'")
    @ApiModelProperty("附件备注")
    private String fileRemark;

    @Column(columnDefinition = "varchar(255) comment '附件地址'")
    @ApiModelProperty("附件地址")
    private String fileUrl;

}
