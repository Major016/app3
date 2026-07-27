package cn.caijiajia.collectionchannel.infrastructure.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.*;

/**
 * 订单标签过滤配置
 *
 * @author shijianpeng
 */
@Data
public class OrderTagTypeFilterConfig implements Serializable {
    private static final long serialVersionUID = -4191271835870234308L;
    /**
     * 过程标黑名单
     */
    private Set<String> processTagTypeBlackList;
    /**
     * 处置标黑名单
     */
    private Set<String> handleTagTypeBlackList;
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
}
