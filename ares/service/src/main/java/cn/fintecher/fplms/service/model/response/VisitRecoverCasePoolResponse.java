package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: SunHao
 * @Description: 外访案件管理回收案件查询Request
 * @Date 2018/9/28
 */

@Data
public class VisitRecoverCasePoolResponse extends CaseInfoResponse {

    @ApiModelProperty("个人回收时间")
    private Date recordFollowInTime;

    @ApiModelProperty("剩余催收天数(催收员和团队)")
    private Integer personalCollectionRemainingDays;

}
