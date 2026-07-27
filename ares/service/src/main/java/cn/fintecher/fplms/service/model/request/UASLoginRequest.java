package cn.fintecher.fplms.service.model.request;

import lombok.Data;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 15:45 2021/1/20
 */
@Data
public class UASLoginRequest {

    private String username;

    private String password;

    private String authCode;
}
