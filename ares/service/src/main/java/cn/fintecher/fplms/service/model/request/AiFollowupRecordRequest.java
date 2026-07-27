package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseFollowupRecordRepair;
import cn.hutool.core.util.ObjectUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * AiFollowupRecordRequest
 */
@Data
public class AiFollowupRecordRequest {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("通话id")
    private String callId;

    @ApiModelProperty("ai模型")
    private String aiModel;

    @ApiModelProperty("沟通结果")
    private String communicateResult;

    @ApiModelProperty("小结")
    private String summary;
}
