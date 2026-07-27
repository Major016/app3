package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.common.enums.FollowupBack;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: qijigui
 * @CreateDate: 2019/3/8 11:35
 * @Description:
 */
@Data
public class SmartCollectionResponse extends CaseInfoResponse {

    @ApiModelProperty("当前催收员")
    private String currentCollector;

    @ApiModelProperty("状态")
    private CollectionStatus collectionStatus;

    @ApiModelProperty("催收反馈")
    private FollowupBack followupBack;

    @ApiModelProperty("案件流入时间")
    private Date followinTime;


}
