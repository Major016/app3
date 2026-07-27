package cn.caijiajia.collection.common.req.repair;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description VerifyPhoneRepairReq
 * @date 2021/3/10 下午4:37
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AxbUnBindingReq {
    private String bindId;//绑定id
}
