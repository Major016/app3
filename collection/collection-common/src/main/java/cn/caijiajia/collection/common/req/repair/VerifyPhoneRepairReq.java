package cn.caijiajia.collection.common.req.repair;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author xun.wang
 * @description VerifyPhoneRepairReq
 * @date 2021/3/10 下午4:37
 */
@Data
@NoArgsConstructor
public class VerifyPhoneRepairReq {

    private List<VerifyPhoneRepairDetail> data;

    @Data
    @NoArgsConstructor
    public static class VerifyPhoneRepairDetail{
        private String userName;
        private String idCard;
        private String phone;
    }
}
