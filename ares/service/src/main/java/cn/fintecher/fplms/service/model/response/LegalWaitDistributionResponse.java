package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.TurnSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: chengyuanbo
 * @Description: 法务案件管理的待分配Response
 * @Date 2020/03/09
 */
@Data
public class LegalWaitDistributionResponse extends CaseInfoResponse {

    @ApiModelProperty(value = "案件流入时间")
    private Date followInTime;

    @ApiModelProperty(value = "流转来源")
    private TurnSource turnSource;

}
