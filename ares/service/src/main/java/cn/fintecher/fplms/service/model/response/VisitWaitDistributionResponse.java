package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.TurnSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: SunHao
 * @Description:
 * @Date 2018/9/27
 */

@Data
public class VisitWaitDistributionResponse extends CaseInfoResponse {


    @ApiModelProperty(value = "案件流入时间")
    private Date followInTime;

    @ApiModelProperty(value = "流转来源")
    private TurnSource turnSource;

}
