package cn.caijiajia.collectionchannel.dto.req.repair;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 获取补全数据请求
 *
 * @author wuqihao
 */
@ApiModel("获取补全数据请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairResultQueryReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用户名（自动填充）", required = false, hidden = true)
    private String userName;

    @ApiModelProperty(value = "批次号", required = true, example = "BATCH20260312001")
    @NotBlank(message = "batchNo不能为空")
    private String batchNo;

    @ApiModelProperty(value = "签名（自动生成）", required = false, hidden = true)
    private String sig;
}
