package cn.caijiajia.collection.common.req.yundianmao;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 上午10:24
 * @Description: 云电猫获取令牌请求结构体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class GetTokenReq {

    @NotEmpty
    private String userName;

    @NotEmpty
    private String password;
}
