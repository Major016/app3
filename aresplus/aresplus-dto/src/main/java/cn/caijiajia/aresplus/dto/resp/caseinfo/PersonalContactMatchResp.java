package cn.caijiajia.aresplus.dto.resp.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * PersonalContactMatchResp
 *
 * @author shijianpeng
 */
@Data
public class PersonalContactMatchResp {
    @ApiModelProperty("联系人Id")
    private String contId;
}
