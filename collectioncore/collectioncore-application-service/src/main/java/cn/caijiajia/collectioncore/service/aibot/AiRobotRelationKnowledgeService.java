package cn.caijiajia.collectioncore.service.aibot;

import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.airobot.text.KnowledgeCategoryItemVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.KnowledgeCategoryTreeVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.KnowledgeSearchItemVo;
import cn.caijiajia.kbcore.common.dto.knowledge.UniversalKnowledgeItem;
import cn.caijiajia.kbcore.common.req.UniversalKnowledgeQueryReq;
import cn.caijiajia.kbcore.common.resp.KnowledgeCategoryItemResp;
import cn.caijiajia.kbcore.common.resp.KnowledgeCategoryTreeResp;
import cn.caijiajia.kbcore.common.resp.ListDataResp;
import cn.caijiajia.kbcore.common.resp.PagingDataResp;
import cn.caijiajia.kbcore.feignclient.KnowledgeCategoryFeignClient;
import cn.caijiajia.kbcore.feignclient.UniversalKnowledgeFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 机器人关联配置 Service
 * 处理底部标签（BOTTOM_TAG）和知识分类配置（KNOWLEDGE）两类关联数据
 */
@Service
@Slf4j
public class AiRobotRelationKnowledgeService {

     @Autowired
     private UniversalKnowledgeFeignClient universalKnowledgeFeignClient;

     @Autowired
     private KnowledgeCategoryFeignClient knowledgeCategoryFeignClient;

    // ==================== 知识点搜索 ====================

    /**
     * 搜索知识点（转发 kbcore）
     * 1. 校验 type 合法（QA/MAP/DIALOG）
     * 2. 调用 kbcore 搜索接口，传入 type/keyword/page/size
     * 3. 组装 KnowledgeSearchItemVo 分页返回
     */
    public PageBean<KnowledgeSearchItemVo> searchKnowledge(String type, String keyword, Integer page, Integer size) {
        Set<String> validTypes = new HashSet<>(Arrays.asList("QA", "ATLAS", "WORKFLOW", "MULTI"));
        if (!validTypes.contains(type)) {
            throw new CjjClientException(500, "不支持的类型：" + type);
        }

        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 20 : Math.min(size, 2000);
        UniversalKnowledgeQueryReq universalKnowledgeQueryReq = new UniversalKnowledgeQueryReq();
        universalKnowledgeQueryReq.setTenant("service");
        universalKnowledgeQueryReq.setKnowPointTypes(Collections.singletonList(type));
        universalKnowledgeQueryReq.setPageNum(pageNum);
        universalKnowledgeQueryReq.setPageSize(pageSize);
        if (StringUtils.isNotBlank(keyword)) {
            universalKnowledgeQueryReq.setTitleKeyword(keyword);
        }

        PagingDataResp<UniversalKnowledgeItem> dataResp;
        try {
            dataResp = universalKnowledgeFeignClient.queryKnowledge(universalKnowledgeQueryReq);
        } catch (RuntimeException e) {
            log.error("搜索知识点失败, type={}, keyword={}, page={}, size={}", type, keyword, pageNum, pageSize, e);
            throw new CjjClientException(500, "搜索知识点失败");
        }
        if (dataResp == null) {
            return new PageBean<>(Collections.emptyList(), 0);
        }

        List<KnowledgeSearchItemVo> list = dataResp.getDataList() == null ? Collections.emptyList()
                : dataResp.getDataList().stream().map(this::buildKnowledgeSearchItemVo).collect(Collectors.toList());
        PageBean<KnowledgeSearchItemVo> pageBean = new PageBean<>();
        pageBean.setPageNum(pageNum);
        pageBean.setPageSize(pageSize);
        pageBean.setTotal(dataResp.getDataCount() == null ? list.size() : dataResp.getDataCount());
        pageBean.setList(list);
        return pageBean;
    }

    /**
     * 构建知识搜索项目VO
     *
     * @param item 项目
     * @return {@link KnowledgeSearchItemVo }
     */
    private KnowledgeSearchItemVo buildKnowledgeSearchItemVo(UniversalKnowledgeItem item) {
        return KnowledgeSearchItemVo.builder()
                .refId(item.getKnowPointCode())
                .refType(item.getKnowPointType())
                .refName(item.getTitle())
                .refQaId(item.getQaId())
                .categoryName(item.getCategoryName())
                .build();
    }


    /**
     * 查询知识类别
     * 调用 kbcore 获取知识分类树，过滤分类的聊天类别分类，返回所有分类树
     *
     * @return {@link List }<{@link KnowledgeCategoryItemVo }>
     */
    public List<KnowledgeCategoryItemVo> queryKnowledgeCategory() {
        ListDataResp<KnowledgeCategoryItemResp> dataResp;
        try {
            dataResp = knowledgeCategoryFeignClient.listKnowledgeCategoryTree();
        } catch (RuntimeException e) {
            log.error("查询知识分类树失败", e);
            throw new CjjClientException(500, "查询知识分类树失败");
        }
        if (dataResp == null || CollectionUtils.isEmpty(dataResp.getDataList())) {
            return Collections.emptyList();
        }
        return dataResp.getDataList().stream()
                .map(this::convertToKnowledgeCategoryItemVo)
                .collect(Collectors.toList());
    }

    /**
     * 将 kbcore 知识分类条目转换为本地 VO，递归转换子分类树。
     *
     * @param resp kbcore 知识分类条目
     * @return 知识分类条目 VO
     */
    private KnowledgeCategoryItemVo convertToKnowledgeCategoryItemVo(KnowledgeCategoryItemResp resp) {
        List<KnowledgeCategoryTreeVo> categoryTree = resp.getCategoryTree() == null
                ? Collections.emptyList()
                : resp.getCategoryTree().stream()
                        .map(this::convertToKnowledgeCategoryTreeVo)
                        .collect(Collectors.toList());
        return KnowledgeCategoryItemVo.builder()
                .knowType(resp.getKnowType())
                .knowTypeName(resp.getKnowTypeName())
                .knowledgeCount(resp.getKnowledgeCount())
                .categoryTree(categoryTree)
                .build();
    }

    /**
     * 将 kbcore 知识分类树节点递归转换为本地 VO。
     *
     * @param resp kbcore 知识分类树节点
     * @return 知识分类树节点 VO
     */
    private KnowledgeCategoryTreeVo convertToKnowledgeCategoryTreeVo(KnowledgeCategoryTreeResp resp) {
        List<KnowledgeCategoryTreeVo> children = resp.getChildren() == null
                ? Collections.emptyList()
                : resp.getChildren().stream()
                        .map(this::convertToKnowledgeCategoryTreeVo)
                        .collect(Collectors.toList());
        return KnowledgeCategoryTreeVo.builder()
                .categoryId(resp.getCategoryId())
                .bdCategoryId(resp.getBdCategoryId())
                .categoryName(resp.getCategoryName())
                .childrenCount(resp.getChildrenCount())
                .children(children)
                .build();
    }
}
