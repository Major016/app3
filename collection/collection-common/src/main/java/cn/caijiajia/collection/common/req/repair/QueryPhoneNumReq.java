package cn.caijiajia.collection.common.req.repair;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description VerifyPhoneRepairReq
 * @date 2021/3/10 下午4:37
 */
@Data
@NoArgsConstructor
public class QueryPhoneNumReq {

    private String batchId;

    private String idCard;
}
