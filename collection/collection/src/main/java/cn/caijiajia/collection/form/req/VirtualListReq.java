package cn.caijiajia.collection.form.req;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author xun.wang
 * @description VirtualListReq
 * @date 2021/3/26 下午1:59
 */
@Data
@NoArgsConstructor
public class VirtualListReq {

//    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "id不能为空")
    private String id;
}
