package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * callId下同屏辅助流水校验请求
 *
 * @author shijianpeng
 */
@ApiModel("callId下同屏辅助流水校验请求")
@Data
public class CaseScreenAssistCallIdCheckReq implements Serializable {
    private static final long serialVersionUID = -5393762924785049160L;
    @NotEmpty(message = "callId列表必须传")
    @ApiModelProperty(value = "callId列表")
    private List<String> callIdList;
}