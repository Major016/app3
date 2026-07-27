package cn.caijiajia.aresplus.dto.resp.caseinfo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 同屏辅助权限校验响应
 *
 * @author shijianpeng
 */
@ApiModel("同屏辅助权限校验响应")
@Data
public class CaseScreenAssistAuthResp implements Serializable {
    private static final long serialVersionUID = -5312136916152255578L;
    @ApiModelProperty(value = "结果")
    private Boolean result;
    @ApiModelProperty(value = "提示信息")
    private String msg;
}