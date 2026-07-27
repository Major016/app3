package cn.caijiajia.aresplus.dto.req.repay;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * OfflineRepayEnjoyTrialReq
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayEnjoyTrialReq {
    @ApiModelProperty(value = "客户号")
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;
    @ApiModelProperty("账单明细")
    @NotEmpty(message = "账单明细不能为空")
    private List<EnjoyInfo> enjoyInfos;

    @ApiModelProperty(value = "当前登录用户信息", hidden = true)
    @NotNull(message = "当前登录用户信息不能为空")
    private BaseUserModel baseUserModel;

    /**
     * 账单明细
     **/
    @Data
    public static class EnjoyInfo {
        @ApiModelProperty("账单号")
        @NotBlank(message = "账单号不能为空")
        private String stmtNo;
    }

}
