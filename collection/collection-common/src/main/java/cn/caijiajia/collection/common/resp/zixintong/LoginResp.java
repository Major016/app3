package cn.caijiajia.collection.common.resp.zixintong;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LoginResp {

    private boolean isSuccess;

    private String msg;

    private String code;

    private String data;

}




