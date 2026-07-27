package cn.caijiajia.aibotengine.resp;

import cn.caijiajia.aibotengine.pojo.bo.CollectWordBO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Collect Word SDK Resp
 *
 * @author zengfan
 * @date 2026/04/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollectWordSdkResp {
    /**
     * sdkType sdk类型
     */
    private String type;
    /**
     * 收集词槽，模块元数据配置信息
     */
    private CollectWordBO collectWordBO;
}
