package cn.caijiajia.themis.domain.asset;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * AssetSmsContractBO
 *
 * @author shijianpeng
 */
@Data
public class AssetSmsContractBO implements Serializable {
    private static final long serialVersionUID = -1442839856844061654L;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("债权主体")
    private String transferSubject;
    @ApiModelProperty("受让方")
    private String assignedSubject;
    @ApiModelProperty("客户姓名")
    private String cusNam;
    @ApiModelProperty("客户手机号")
    private String phone;
    @ApiModelProperty("发送时间")
    private Date sendAt;
    @ApiModelProperty("短信内容")
    private String smsContent;
}
