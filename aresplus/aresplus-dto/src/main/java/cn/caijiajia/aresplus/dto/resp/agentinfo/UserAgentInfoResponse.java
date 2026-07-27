package cn.caijiajia.aresplus.dto.resp.agentinfo;

import cn.caijiajia.aresplus.domain.vo.UserAgentInfoVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAgentInfoResponse {

    @ApiModelProperty("数据")
    List<UserAgentInfoVo> content;

    @ApiModelProperty("总条数")
    Long totalElements;

}
