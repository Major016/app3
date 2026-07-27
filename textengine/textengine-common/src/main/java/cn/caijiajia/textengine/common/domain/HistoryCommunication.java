package cn.caijiajia.textengine.common.domain;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 历史沟通结果
 *
 * @author yaosongbing
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoryCommunication {

    /**
     * 沟通结果
     * 例如：拒绝还款-首次、承诺还款、部分还款等
     */
    private String result;

    /**
     * 结果描述
     * 例如：客户明确表示手里没钱，暂时无法还款，并主动挂断
     */
    private String resultDesc;

    /**
     * 结果记录时间
     * 格式：yyyy-MM-dd HH:mm:ss
     * 例如：2025-10-01 20:00:00
     */
    private String resultDateTime;
}
