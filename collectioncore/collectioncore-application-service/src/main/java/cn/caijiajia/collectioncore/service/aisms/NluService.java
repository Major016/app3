package cn.caijiajia.collectioncore.service.aisms;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.NluResultBo;
import cn.caijiajia.collectioncore.domain.bo.NluStandardQuestion;
import cn.caijiajia.collectioncore.infrastructure.repository.aicc.KnowledgeExtendsMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.aicc.KnowledgeInfosMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.aicc.OcSceneNodesMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.aicc.OcSceneNodesRelationMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.KnowledgeExtends;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.KnowledgeInfos;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.OcSceneNodes;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.OcSceneNodesRelation;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * NluService
 *
 * @author liuxiang2640
 * @date 2024/6/19
 */
@Service
@Slf4j
public class NluService {

    @Resource
    private KnowledgeExtendsMapper knowledgeExtendsMapper;
    @Resource
    private KnowledgeInfosMapper knowledgeInfosMapper;
    @Resource
    private OcSceneNodesMapper ocSceneNodesMapper;
    @Resource
    private OcSceneNodesRelationMapper ocSceneNodesRelationMapper;
    @Resource
    private Configs configs;


    /**
     * 根据捷通nlu接口返回的识别结果（可能是扩展问），查询捷通数据库获取标准问
     *
     * @param nluResultBo nlu识别结果
     * @return 标准问（或nluResults）
     */
    public NluStandardQuestion getStandardQuestion(NluResultBo nluResultBo) {
        log.info("开始获取标准问，输入的nlu接口返回的nluResultBo,{}", JSON.toJSONString(nluResultBo));
        List<String> lastHitConditions = nluResultBo.getLastHitConditions();
        List<String> lastHitIds = nluResultBo.getLastHitIds();
        if (CollectionUtils.isEmpty(lastHitConditions) || CollectionUtils.isEmpty(lastHitIds) ) {
            return NluStandardQuestion.builder().standardQuestion(lastHitConditions).queryStandardQuestionSuccess(false).build();
        }
        List<String> nodeCodes = lastHitIds.stream().map(lastHitId -> lastHitId.split("_")[1]).collect(Collectors.toList());
        log.info("第一步将lastHitIds,{},按下划线切割后得到nodeCodes,{}", JSON.toJSONString(lastHitIds), JSON.toJSONString(nodeCodes));
        if (CollectionUtils.isEmpty(nodeCodes)) {
            return NluStandardQuestion.builder().standardQuestion(lastHitConditions).queryStandardQuestionSuccess(false).build();
        }

        List<OcSceneNodes> ocSceneNodesList=ocSceneNodesMapper.listByNodeCodes(nodeCodes);
        log.info("第二步根据nodeCodes查询到节点信息为,{}", JSON.toJSONString(ocSceneNodesList));
        List<String> nodeUidList = ocSceneNodesList.stream().map(OcSceneNodes::getTUid).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(nodeUidList)) {
            return NluStandardQuestion.builder().standardQuestion(lastHitConditions).queryStandardQuestionSuccess(false).build();
        }
        List<OcSceneNodesRelation> ocSceneNodesRelationList=ocSceneNodesRelationMapper.listByNodeUids(nodeUidList);
        log.info("第三步根据nodeUidList查询节点绑定的知识uid集合ocSceneNodesRelationList信息为,{}", JSON.toJSONString(ocSceneNodesRelationList));
        if (CollectionUtils.isEmpty(ocSceneNodesRelationList)) {
            return NluStandardQuestion.builder().standardQuestion(lastHitConditions).queryStandardQuestionSuccess(false).build();
        }
        List<String> knowUidList = ocSceneNodesRelationList.stream().map(OcSceneNodesRelation::getRelationUid).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(knowUidList)) {
            return NluStandardQuestion.builder().standardQuestion(lastHitConditions).queryStandardQuestionSuccess(false).build();
        }
        log.info("第四步根据knowUidList,{}查询标准问表", JSON.toJSONString(knowUidList));
        List<KnowledgeInfos> knowledgeInfos = knowledgeInfosMapper.listKnowledgeInfos(configs.getOrgCode(), nluResultBo.getLastHitConditions(),knowUidList);
        log.info("第四步查询到的标准问,{}",  JSON.toJSONString(knowledgeInfos));
        if (CollectionUtils.isNotEmpty(knowledgeInfos)) {
            return NluStandardQuestion.builder().standardQuestion(knowledgeInfos.stream().map(KnowledgeInfos::getQuestion).collect(Collectors.toList())).queryStandardQuestionSuccess(true).build();
        }

        List<KnowledgeExtends> knowledgeExtends = knowledgeExtendsMapper.listKnowledgeExtends(configs.getOrgCode(), nluResultBo.getLastHitConditions(),knowUidList);
        log.info("第五步查询扩展问,{}",  JSON.toJSONString(knowledgeExtends));
        List<String> knowUids = knowledgeExtends.stream().map(KnowledgeExtends::getKnowUid).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(knowUids)) {
            return NluStandardQuestion.builder().standardQuestion(lastHitConditions).queryStandardQuestionSuccess(false).build();
        }
        log.info("第六步根据knowUids,{}查询标准问",  JSON.toJSONString(knowUids));
        List<KnowledgeInfos> listByKnowUidList = knowledgeInfosMapper.listByKnowUidList(knowUids);
        log.info("第六步查询到的标准问记录集合为,{}", JSON.toJSONString(listByKnowUidList));
        if (CollectionUtils.isEmpty(listByKnowUidList)) {
            return NluStandardQuestion.builder().standardQuestion(lastHitConditions).queryStandardQuestionSuccess(false).build();
        }
        List<String> standardQuestions = listByKnowUidList.stream().map(KnowledgeInfos::getQuestion).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        log.info("standardQuestions,{}", JSON.toJSONString(standardQuestions));
        if (CollectionUtils.isEmpty(standardQuestions)) {
            log.info("standardQuestions为空，返回nluResults");
            return NluStandardQuestion.builder().standardQuestion(lastHitConditions).queryStandardQuestionSuccess(false).build();
        }
        return NluStandardQuestion.builder().standardQuestion(standardQuestions).queryStandardQuestionSuccess(true).build();

    }

    /**
     * 转换MD5
     *
     * @param sourceStr 原始字符串
     * @return md5后的字符传
     */
    public static String mD5Lowercase32(String sourceStr) {
        String result = "";
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            md.update(sourceStr.getBytes());
            byte[] b = md.digest();
            StringBuilder buf = new StringBuilder();
            for (int j : b) {
                int i = j;
                if (i < 0) {
                    i += 256;
                }
                if (i < 16) {
                    buf.append("0");
                }
                buf.append(Integer.toHexString(i));
            }
            result = buf.toString();
        } catch (Exception e) {
            log.info("mD5Lowercase32 Exception，输入的sourceStr,{}", sourceStr, e);
        }
        return result;
    }

}
