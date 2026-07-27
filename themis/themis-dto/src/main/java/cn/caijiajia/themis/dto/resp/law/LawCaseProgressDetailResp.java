package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * The type Law case progress detail resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "LawCaseProgressDetailResp",description = "案件进展详情响应实体")
public class LawCaseProgressDetailResp {
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不为空")
    private String orderNo;

    @ApiModelProperty("案件进展")
    @NotBlank(message = "案件进展不为空")
    private String progressType;

    @ApiModelProperty("案件内容")
    private String progressContent;

    @ApiModelProperty("附件内容")
    private List<FileUploadInfoResp> attachContent;
}
