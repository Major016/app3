package cn.caijiajia.aresplus.dto.req.system;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
public class UserRequest implements Serializable {
    private static final long serialVersionUID = -3489645225534100645L;
    /**
     * userId
     */
    @NotNull(message = "用户Id必填")
    private Long userId;
}
