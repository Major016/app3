package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * inbound发送信息
 */
@Data
public class InboundSendMsgReq implements Serializable {
    //序列化版本号
    private static final long serialVersionUID = -10801916210L;

    /**
     * 客户编号
     */
    @ApiModelProperty("客户编号")
    private String caseNumber;
    /**
     * 业务场景码
     */
    @ApiModelProperty("业务场景编号")
    private String businessCode;


}
