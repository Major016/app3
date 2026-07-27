package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnSource;
import cn.fintecher.fplms.common.enums.TurnType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 *  @author: qijigui
 * @Date: 2018-11-02 10:40
 * @Description:
 */
@Data
public class CaseTurnRecordResponse {

    @ApiModelProperty(notes = "申请号")
    private String caseNumber;

    @ApiModelProperty(notes = "客户姓名")
    private String personalName;

    @ApiModelProperty(notes = "身份证号码")
    private String idCard;

    @ApiModelProperty(notes = "逾期阶段")
    private Integer overduePeriod;

    @ApiModelProperty(notes = "案件类型")
    private TurnSource turnSource;

    @ApiModelProperty(notes = "流转类型")
    private TurnGoal turnGoal;

    @ApiModelProperty(notes = "流转方式")
    private TurnType turnType;

    @ApiModelProperty(notes = "案件流转时间")
    private Date caseTurnTime;

    @ApiModelProperty("催收员姓名")
    private String lastCollectorName;

    @ApiModelProperty("催收员Id")
    private Long lastCollectorId;

    @ApiModelProperty("催收员姓名")
    private String currentCollectorName;

    @ApiModelProperty("催收员Id")
    private Long currentCollectorId;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;


}
