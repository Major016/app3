package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class AppResponse {

    private String uid;

    @ApiModelProperty("时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date rcdTim;
    @ApiModelProperty("自动采集的bs地址")
    private String lbsAdr1m;
    @ApiModelProperty("起始时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date fstTim;
    @ApiModelProperty("结束时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date endTim;
    @ApiModelProperty("近一个月bs登录地址")
    private String botAppLbs;
    @ApiModelProperty("近一个月登录总次数")
    private String cntLbs;
    @ApiModelProperty("统计次数")
    private String cntLad1m;
    @ApiModelProperty("是否触发借款页面")
    private String isLndPge;
    @ApiModelProperty("是否触发还款页面")
    private String isRepPge;


}
