package cn.caijiajia.collection.common.resp.bairong;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 百融登录响应参数
 *
 * @author admin
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BaiRongLoginResp {

    private String code;
    private String tokenid;

}

