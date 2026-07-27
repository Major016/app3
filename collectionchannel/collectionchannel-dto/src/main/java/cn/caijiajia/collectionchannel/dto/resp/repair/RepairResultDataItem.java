package cn.caijiajia.collectionchannel.dto.resp.repair;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 补全数据项
 *
 * @author wuqihao
 */
@ApiModel("补全数据项")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairResultDataItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("SHA256加密的身份证号")
    private String cardId;

    @ApiModelProperty("修复状态: success-成功, fail-失败")
    private String repairStatus;

    @ApiModelProperty("修复类型/渠道: unicom-联通, mobile-移动等")
    private String repairType;

    @ApiModelProperty("虚拟号列表")
    private List<String> virtualId;

    @ApiModelProperty("修复成功日期 yyyy-MM-dd")
    private String startDate;

    @ApiModelProperty("修复数据过期日期 yyyy-MM-dd")
    private String endDate;

    /**
     * 是否修复成功
     */
    public boolean isSuccess() {
        return "success".equals(repairStatus);
    }

    /**
     * 是否修复失败
     */
    public boolean isFail() {
        return "fail".equals(repairStatus);
    }
}
