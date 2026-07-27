package cn.caijiajia.collection.common.req.bairong;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author admin
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BaiRongLoginReq {

    private String userName;

    private String password;

    private String apiCode;
}

