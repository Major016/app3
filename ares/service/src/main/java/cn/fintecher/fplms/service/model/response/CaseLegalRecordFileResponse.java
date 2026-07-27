package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.model.BaseEntity;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseLegalRecord;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 18:32 2021/4/9
 */
@Data
public class CaseLegalRecordFileResponse extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("诉讼案件id")
    private Long caseLegalRecordId;

    @ApiModelProperty("案件id")
    private Long caseId;

    @ApiModelProperty("附件名称")
    private String fileName;

    @ApiModelProperty("附件备注")
    private String fileRemark;

    @ApiModelProperty("附件地址")
    private String fileUrl;
}
