package cn.caijiajia.aresplus.dto.req.user;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 名称列表请求
 */
@Data
public class UserNameListRequest {
    /**
     * 名称列表
     */
    @NotNull(message = "名称列表")
    private List<String> userNameList;

}
