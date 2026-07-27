package cn.caijiajia.collection.common.req.ziyintong;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LoginVerifyReq {

    @NotEmpty
    private String userName;

    @NotEmpty
    private String passWord;
}
