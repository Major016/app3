package cn.caijiajia.collectionchannel.dto.req.repair;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * 修复失联请求
 *
 * @author generated
 */
@ApiModel("修复失联请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairLosserReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用户名（自动填充）", required = false, hidden = true)
    private String userName;

    @ApiModelProperty(value = "批次号", required = true, example = "BATCH20260312001")
    @NotBlank(message = "batchNo不能为空")
    private String batchNo;

    @ApiModelProperty(value = "业务代码（自动填充）", required = false, hidden = true)
    private String opCode;

    @ApiModelProperty(value = "签名（自动生成）", required = false, hidden = true)
    private String sig;

    @ApiModelProperty(value = "数据列表", required = true)
    @NotEmpty(message = "dataList不能为空")
    @Size(max = 1000, message = "dataList最多1000条记录")
    @Valid
    private List<RepairLosserDataItem> dataList;
}
