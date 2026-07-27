package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.RoleModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * @Author tzl
 * @Date 2021/6/19 14:42
 * @Desc
 */
@Data
public class PlcRoleNameWithNotMatchSponse {

    @ApiModelProperty(value = "返回数据")
    private Page<RoleModel> data;

    @ApiModelProperty(value = "未查询到的角色名称集合")
    private List<String> roleNamesNotFind;

}
