package cn.caijiajia.aibotengine.resp;

import cn.caijiajia.aibotengine.pojo.bo.InfoConfirmSdkBO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 信息确认SDK回复
 *
 * @author zengfan
 * @date 2026/04/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfoConfirmSdkResp {
    /**
     * sdkType sdk类型
     */
    private String type;
    /**
     * 信息确认模块配置信息
     */
    private InfoConfirmSdkBO infoConfirmSdkBO;
}
