package cn.caijiajia.collection.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 是否themis系统案件
 *
 * @author shijianpeng
 */
@ApiModel(description = "是否themis系统案件响应")
@Data
public class ThemisCaseJudgeResp implements Serializable {
    private static final long serialVersionUID = 5461382554479036078L;
    @ApiModelProperty("返回值")
    private Boolean result;
}
