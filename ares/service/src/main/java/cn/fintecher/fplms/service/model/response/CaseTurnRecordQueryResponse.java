package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnSource;
import cn.fintecher.fplms.common.enums.TurnType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

/**
 *  @author
 */
@Data
public class CaseTurnRecordQueryResponse {

    @ApiModelProperty(notes = "申请号")
    private String caseNumber;

    @ApiModelProperty(notes = "客户姓名")
    private String personalName;

    @ApiModelProperty(notes = "身份证号码")
    private String idCard;

    @ApiModelProperty(notes = "案件类型")
    @Enumerated(EnumType.STRING)
    private TurnSource turnSource;

    @ApiModelProperty(notes = "流转类型")
    @Enumerated(EnumType.STRING)
    private TurnGoal turnGoal;

    @ApiModelProperty(notes = "流转方式")
    @Enumerated(EnumType.STRING)
    private TurnType turnType;

    @ApiModelProperty(notes = "案件流转时间")
    private Date caseTurnTime;

    @ApiModelProperty("上一个催收员姓名")
    private String lastCollectorName;

    @ApiModelProperty("当前催收员姓名")
    private String currentCollectorName;


}
