package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.LegalStage;
import cn.fintecher.fplms.common.enums.TreatmentType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 16:14 2021/2/27
 */
@Data
public class CaseLegalRecordResponse {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("诉讼阶段")
    private LegalStage legalStage;

    @ApiModelProperty("登记时间")
    private Date timeCreated;

    @ApiModelProperty("登记人员")
    private String operatorRealName;

    @ApiModelProperty("处理方式")
    private TreatmentType treatmentType;

    @ApiModelProperty("原告信息")
    private String plaintiffInfo;

    @ApiModelProperty("被告人姓名")
    private String defendantName;

    @ApiModelProperty("法院/仲裁委")
    private String court;

    @ApiModelProperty("是否立案")
    private CommonFlag isRegister;

    @ApiModelProperty("是否开庭")
    private CommonFlag isOpen;

    @ApiModelProperty("是否执行")
    private CommonFlag isExecute;

    @ApiModelProperty("是否结案")
    private CommonFlag isClose;

}
