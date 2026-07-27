package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通知中心回调外呼文本信息
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CallDetail {
    private String ai;

    private String cust;
}
