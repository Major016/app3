package cn.caijiajia.aresplus.dto.req.system;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * UserModifyRequest
 *
 * @author shijianpeng
 */
@Data
public class UserModifyRequest implements Serializable {
    private static final long serialVersionUID = -4308466282347262261L;
    /**
     * userId
     */
    @NotNull(message = "用户Id必填")
    private Long userId;
    /**
     * oldPassword
     */
    @NotBlank(message = "旧密码必填")
    private String oldPassword;
    /**
     * newPassword
     */
    @NotBlank(message = "新密码必填")
    private String newPassword;
}
