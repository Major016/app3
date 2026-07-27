package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文件名：AiTimbreJobCacheParamBo
 * 创建日期：2025/8/18
 * 作者：wangtianqi
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiTimbreJobCacheParamBo {

    /**
     * 音调缓存key
     */
    private List<String> timbreKeys;

    /**
     * 是否强制刷新缓存
     */
    private boolean forceRefresh;


    /**
     * 刷新进度: 1 表示oc_scence_nodes, 2 表示oc_scence_node_conditions
     */
    private int progressTable;

    /**
     * 当前页
     */
    private int page;
}