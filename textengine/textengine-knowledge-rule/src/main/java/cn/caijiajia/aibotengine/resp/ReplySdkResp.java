package cn.caijiajia.aibotengine.resp;

import cn.caijiajia.aibotengine.pojo.bo.ReplySdkBO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 回复 SDK 回复
 *
 * @author zengfan
 * @date 2026/04/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplySdkResp {
    /**
     * sdkType sdk类型
     */
    private String type;
    /**
     * 回复确认模块配置信息
     */
    private ReplySdkBO replySdkBO;
}
