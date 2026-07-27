package cn.caijiajia.collectionchannel.dto.vo.log;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 登陆日志
 *
 * @author shijianpeng
 */
@ApiModel("登陆日志")
@Data
public class LoginLogVO implements Serializable {
    private static final long serialVersionUID = 1211753166345631754L;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("时间")
    private Date rcdTim;
    @ApiModelProperty("自动采集的bs地址")
    private String lbsAdr1m;
    @ApiModelProperty("起始时间")
    private Date fstTim;
    @ApiModelProperty("结束时间")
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
