package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: chengyuanbo
 * @Description: 法务案件管理回收案件查询Request
 * @Date 2020/3/9
 */
@Data
public class LegalRecoverCasePoolResponse extends CaseInfoResponse {

    @ApiModelProperty("回收时间")
    private Date recordFollowInTime;

    @ApiModelProperty("剩余催收天数(催收员和团队)")
    private Integer personalCollectionRemainingDays;

}
