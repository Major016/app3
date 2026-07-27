package cn.caijiajia.collectionchannel.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * baseReq
 *
 * @author shijianpeng
 */
@ApiModel("基础请求")
@Data
public class BaseReq implements Serializable {
    private static final long serialVersionUID = 9123139269494152168L;
    @ApiModelProperty("渠道编码")
    @NotBlank(message = "tenantCode不能为空")
    private String tenantCode;
    @ApiModelProperty("channelCustNo")
    private String channelCustNo;
    @ApiModelProperty("操作人Id")
    private Long operatorId;
    @ApiModelProperty("操作人")
    private String operatorName;
}
