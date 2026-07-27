package cn.caijiajia.aresplus.dto.req.agentinfo;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetAllUserListRequest extends PageRequest {

    private static final long serialVersionUID = 2051366182449751225L;


    @ApiModelProperty("员工姓名")
    private String realName;

    @ApiModelProperty("用户名")
    private List<String> userNames;

    @ApiModelProperty("度言账号")
    private List<String> accountIds;

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("度言账号")
    private String accountId;


}