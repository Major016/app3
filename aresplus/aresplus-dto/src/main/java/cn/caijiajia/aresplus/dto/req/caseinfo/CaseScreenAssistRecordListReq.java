package cn.caijiajia.aresplus.dto.req.caseinfo;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 同屏辅助流水列表请求
 *
 * @author shijianpeng
 */
@ApiModel("同屏辅助流水列表请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class CaseScreenAssistRecordListReq extends PageRequest {
    private static final long serialVersionUID = 630411851372497421L;
    @NotBlank(message = "客户号必须传")
    @ApiModelProperty(value = "客户号", required = true)
    private String caseNumber;
    @NotBlank(message = "话务Id必须传")
    @ApiModelProperty(value = "话务Id", required = true)
    private String callId;
}
