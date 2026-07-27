package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.vo.UserAgentInfoVo;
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
