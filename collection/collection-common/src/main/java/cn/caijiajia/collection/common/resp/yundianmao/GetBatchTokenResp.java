package cn.caijiajia.collection.common.resp.yundianmao;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 上午10:21
 * @Description: 账号密码获取batchToken返回结构体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class GetBatchTokenResp {

    private boolean success;

    /**
     * 如果成功，返回的为token值
     */
    private String data;

}




