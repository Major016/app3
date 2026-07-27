package cn.caijiajia.collection.common.req;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wdy
 * @date 2022-09-14
 */
@Data
public class QueryValueListReq {

    @NotNull(message = "uid is not null")
    private String uid;

    @NotNull(message = "keys is not null")
    private List<String> keys;
}
