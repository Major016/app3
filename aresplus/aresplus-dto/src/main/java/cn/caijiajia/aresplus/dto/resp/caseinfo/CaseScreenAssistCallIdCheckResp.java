package cn.caijiajia.aresplus.dto.resp.caseinfo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * callId下同屏辅助流水校验响应
 *
 * @author shijianpeng
 */
@ApiModel("callId下同屏辅助流水校验响应")
@Data
public class CaseScreenAssistCallIdCheckResp implements Serializable {
    private static final long serialVersionUID = -8082561887992058970L;
    @ApiModelProperty(value = "callId列表")
    private List<String> callIdList;
}
