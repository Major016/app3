package cn.caijiajia.aresplus.dto.resp.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * BlackCaseCheckResp
 *
 * @author shijianpeng
 */
@Data
public class BlackCaseCheckResp {
    @ApiModelProperty(value = "黑名单案件标识：Y-是，N-否，TY-停催可访问，TN-停催不能访问，NT-未停催,ERR-非法", required = true)
    private String blackCaseFlag;
}
