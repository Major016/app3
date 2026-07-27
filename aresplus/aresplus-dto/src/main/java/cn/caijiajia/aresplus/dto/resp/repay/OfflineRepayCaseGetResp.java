package cn.caijiajia.aresplus.dto.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * OfflineRepayCaseGetResp
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayCaseGetResp {
    @ApiModelProperty("客户姓名")
    private String customerName;
    @ApiModelProperty("手机号[脱敏]")
    private String phoneNum;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("客户号")
    private String caseNumber;
}