package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @description ai通话记录请求
 * @author wdy
 * @date 2022-03-02
 */
@Data
public class AiCallRecordReq {
    @ApiModelProperty("ai唯一流水号")
    String aiCallSerial;
    @ApiModelProperty("供应商侧一通电话唯一流水号")
    String connId;
    @ApiModelProperty("客户编号")
    String caseNumber;

    @ApiModelProperty("ai供应商")
    String aiServiceType;

    @ApiModelProperty("话务供应商")
    String telService;

    @ApiModelProperty("呼入时间")
    @JSONField(format = DateUtils.YMDHMS2)
    Date callinTime;

    @ApiModelProperty("主叫号码-虚拟号")
    String ani;

    @ApiModelProperty("路由编号")
    String routeNo;
}
