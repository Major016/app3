package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * PlcUserHccWithNotMatchResponse
 * @Author tzl
 * @Date 2021/6/19 14:42
 * @Desc
 */
@Data
public class PlcUserHccWithNotMatchResponse {

    @ApiModelProperty(value = "返回数据")
    private Page<PlcUserHccResponse> data;

    @ApiModelProperty(value = "未查询到的员工工号")
    private List<String> employeeNumbersNotFind;

    @ApiModelProperty(value = "未查询到的员工坐席号")
    private List<String> agentIdsNotFind;

}
