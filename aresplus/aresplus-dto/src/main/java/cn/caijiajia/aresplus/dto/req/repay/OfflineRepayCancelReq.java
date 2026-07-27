package cn.caijiajia.aresplus.dto.req.repay;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * OfflineRepayCancelReq
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayCancelReq {
    @ApiModelProperty(value = "预约单号")
    @NotBlank(message = "预约单号不能为空")
    private String reserveNo;

    @ApiModelProperty(value = "当前登录用户信息", hidden = true)
    @NotNull(message = "当前登录用户信息不能为空")
    private BaseUserModel baseUserModel;
}
