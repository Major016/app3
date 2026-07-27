package cn.caijiajia.collection.common.resp.woyang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author changyong
 * @date 2020/4/26 | 11:39 上午
 *
 * @Description: 沃央还款接口返回结构体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RepayRecordResp {

    // -1-参数为空 1-成功 0-客户不存在
    private String retCode;

    /**
     * 订单号
     */
    private String resBizNo;

}




