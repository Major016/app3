package cn.caijiajia.collection.bo;

import lombok.Data;

import java.io.Serializable;
import java.util.*;

/**
 * 订单标签过滤配置
 *
 * @author shijianpeng
 */
@Data
public class OrderTagTypeFilterConfigBO implements Serializable {
    private static final long serialVersionUID = -4191271835870234308L;
    /**
     * 过程标黑名单
     */
    private List<String> processTagTypeBlackList;
    /**
     * 处置标黑名单
     */
    private List<String> handleTagTypeBlackList;
    /**
     * 离线DataTag
     */
    private List<String> dataTagList;
    /**
     * 过程标-描述
     */
    private Map<String, String> processTagTypeCodeDesc;
    /**
     * 处置标-描述
     */
    private Map<String, String> handleTagTypeCodeDesc;

    /**
     * defaultConfig
     *
     * @return LoginConfig
     */
    public static OrderTagTypeFilterConfigBO defaultConfig() {
        OrderTagTypeFilterConfigBO config = new OrderTagTypeFilterConfigBO();
        config.setProcessTagTypeBlackList(Arrays.asList("PRE_SOLD", "LITIGATION"));
        config.setHandleTagTypeBlackList(Collections.singletonList("SOLD"));
        config.setDataTagList(Arrays.asList("asset_trans", "lawsuit"));
        config.setProcessTagTypeCodeDesc(new HashMap<>());
        config.setHandleTagTypeCodeDesc(new HashMap<>());
        return config;
    }
}
