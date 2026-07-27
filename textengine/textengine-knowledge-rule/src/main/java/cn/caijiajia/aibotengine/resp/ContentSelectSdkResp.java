package cn.caijiajia.aibotengine.resp;

import cn.caijiajia.aibotengine.pojo.bo.ContentSelectSdkBO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;


/**
 * 内容选择 SDK 代表
 *
 * @author zengfan
 * @date 2026/04/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentSelectSdkResp {

    /**
     * sdkType sdk类型
     */
    private String type;
    /**
     * 八斗底表配置api接口调用响应结果
     */
    private Map<String, Object> resultMap;
    /**
     * 列表展示结果字符串list
     */
    private String ordersList;

    /**
     * 1是List Object 2 List  String
     */
    private String ordersType;
    /**
     * 模块元数据配置信息
     */
    private ContentSelectSdkBO contentSelectSdkBO;
    /**
     * 唯一性字段
     */
    private String uniqueFieldKey;
    /**
     * api响应参数key
     */
    private String apiResponseDataKey;


}
