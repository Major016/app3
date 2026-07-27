package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The type Send transfer sms req.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/10
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class SendTransferSmsReq {
    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("序列号，回调用")
    private String bizId;

    @ApiModelProperty("手机号")
    private String recMobile;

    @ApiModelProperty("模板code")
    private String trigger;

    /**
     * 以上模板必填，以下是自定义参数
     */
    @ApiModelProperty("案件客户姓名")
    private String cus_nam;

    @ApiModelProperty("案件订单号")
    private String ord_no;

    @ApiModelProperty("案件担保公司名称")
    private String rd_nam;

    @ApiModelProperty("批次受让主体名称")
    private String zr_nam;

    @ApiModelProperty("案件资金方名称")
    private String bnk_no;

    @ApiModelProperty("批次债权主体公司名称")
    private String hgzt;

}
