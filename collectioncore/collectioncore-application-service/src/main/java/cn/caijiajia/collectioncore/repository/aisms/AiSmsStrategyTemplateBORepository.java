package cn.caijiajia.collectioncore.repository.aisms;

import cn.caijiajia.collectioncore.common.req.aisms.AiSmsStrategyTemplateQueryRequest;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsStrategyTemplateResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.aisms.AiSmsStrategyTemplateStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aisms.AiSmsStrategyTemplateMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsStrategyTemplate;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.github.pagehelper.PageHelper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 交互式短信策略模板DAO操作
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/22 17:00
 */

@Repository
public class AiSmsStrategyTemplateBORepository {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AiSmsStrategyTemplateMapper aiSmsStrategyTemplateMapper;

    @Autowired
    private AiSmsStrategyTemplateStructMapper aiSmsStrategyTemplateStructMapper;

    @Autowired
    private Configs configs;

    /**
     * 短信策略模板新增
     * @param aiSmsStrategyTemplate 参数
     * @return 新增数量
     */
    public Integer add(AiSmsStrategyTemplate aiSmsStrategyTemplate) {
        if (Objects.nonNull(aiSmsStrategyTemplate)) {
            return aiSmsStrategyTemplateMapper.save(aiSmsStrategyTemplate);
        }
        return new Integer(0);
    }

    /**
     * 根据bizKey判断策略是否已配置
     * @param bizKey 经营计划key
     * @return 短信策略模板实体
     */
    public AiSmsStrategyTemplate getByBizKey(String bizKey) {
        Condition<AiSmsStrategyTemplate> graphCondition = new Condition<>(AiSmsStrategyTemplate.class);
        // 查询条件策略模板code
        graphCondition.and()
                .andEqual(AiSmsStrategyTemplate::getBizKey, bizKey);

        // 查询
        AiSmsStrategyTemplate aiSmsStrategyTemplate = aiSmsStrategyTemplateMapper.findOne(graphCondition);
        return aiSmsStrategyTemplate;
    }

    /**
     * 根据模板code查询模板策略数据
     * @param code 策略模板code
     * @return 短信策略模板实体
     */
    public AiSmsStrategyTemplate getByTemplateCode(String code) {
        Condition<AiSmsStrategyTemplate> graphCondition = new Condition<>(AiSmsStrategyTemplate.class);
        // 查询条件策略模板code
        graphCondition.and()
                .andEqual(AiSmsStrategyTemplate::getStrategyTemplateCode, code);

        // 查询
        AiSmsStrategyTemplate aiSmsStrategyTemplate = aiSmsStrategyTemplateMapper.findOne(graphCondition);
        return aiSmsStrategyTemplate;
    }

    /**
     * 更新短信策略模板
     * @param aiSmsStrategyTemplate 模板
     * @return 更新数量
     */
    public Integer updateStrategyTemplateById(AiSmsStrategyTemplate aiSmsStrategyTemplate) {
        return aiSmsStrategyTemplateMapper.updateByPrimaryKey(aiSmsStrategyTemplate);
    }

    /**
     * 删除短信策略模板
     * @param id ID
     * @return 更新数量
     */
    public Integer deleteStrategyTemplateById(Long id) {
        return aiSmsStrategyTemplateMapper.deleteByPrimaryKey(id);
    }

    /**
     * 查询数据详细信息
     * @param id id
     * @return 详细信息
     */
    public AiSmsStrategyTemplate getDetailAiSmsStrategyTemplate(Long id) {
        return aiSmsStrategyTemplateMapper.findByPrimaryKey(id);
    }

    /**
     * 分页查询
     * @param condition 查询条件
     * @return 详细信息
     */
    public PageBean<AiSmsStrategyTemplateResp> queryAiSmsStrategyTemplateRecord(AiSmsStrategyTemplateQueryRequest condition) {

        // 分页条件check
        int pageNo =  condition.getPageNo();
        int pageSize = condition.getPageSize();

        // 分页查询条件组装 begin
        Condition<AiSmsStrategyTemplate> graphCondition = new Condition<>(AiSmsStrategyTemplate.class);
        graphCondition.and()
                .andEqual(AiSmsStrategyTemplate::getTenent, condition.getTenent());// 租户必传
        if (StringUtils.isNotBlank(condition.getStrategyTemplateCode())) {
            graphCondition.and().andEqual(AiSmsStrategyTemplate::getStrategyTemplateCode, condition.getStrategyTemplateCode());// 模板code
        }
        if (StringUtils.isNotBlank(condition.getStrategyTemplateName())) {
            graphCondition.and().andLike(AiSmsStrategyTemplate::getStrategyTemplateName, "%"+condition.getStrategyTemplateName()+"%");// 模板name
        }
        if (StringUtils.isNotBlank(condition.getBizKey())) {
            graphCondition.and().andEqual(AiSmsStrategyTemplate::getBizKey, condition.getBizKey());// 经营计划key
        }
        if (StringUtils.isNotBlank(condition.getCreatedBy())) {
            graphCondition.and().andEqual(AiSmsStrategyTemplate::getCreatedBy, condition.getCreatedBy());// 创建人
        }
        Long count = aiSmsStrategyTemplateMapper.countByCondition(graphCondition);// 查询条件设置

        PageHelper.startPage(pageNo, pageSize); // 分页条件设置
        // 分页查询条件组装 end

        List<AiSmsStrategyTemplateResp> aiSmsStrategyTemplateRespList = new ArrayList<>();
        PageBean<AiSmsStrategyTemplateResp> resultPage = new PageBean<>();

        //  分页数据查询
        List<AiSmsStrategyTemplate> aiRecordList = aiSmsStrategyTemplateMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort(StringUtils.isNotBlank(condition.getSortCondition()) ? condition.getSortCondition() : "updated_at", Direction.DESC));

        // 响应类映射转换
        if (CollectionUtil.isNotEmpty(aiRecordList)) {
            aiRecordList.forEach(item -> {
                AiSmsStrategyTemplateResp aiCallRecordResp = aiSmsStrategyTemplateStructMapper.mapStrategyTemplateResp(item);
                Map<String,String> tenentMap =configs.getTenentList();
                if (tenentMap.containsKey(item.getTenent())) {
                    aiCallRecordResp.setTenentName(tenentMap.get(item.getTenent()));
                }
                aiSmsStrategyTemplateRespList.add(aiCallRecordResp);
            });
            resultPage.setList(aiSmsStrategyTemplateRespList);
            resultPage.setTotal(count);
        } else {
            resultPage.setList(new ArrayList<>());
            resultPage.setTotal(0);
        }
        return resultPage;
    }

    /**
     * 查询租户下的策略名称
     * @param tenent 租户
     * @return 策略名称数据
     */
    public List<String> getAiSmsStrategyTemplateName(List<String> tenent) {
        Condition<AiSmsStrategyTemplate> graphCondition = new Condition<>(AiSmsStrategyTemplate.class);
        graphCondition.and()
                .andIn(AiSmsStrategyTemplate::getTenent, tenent);// 租户必传
        List<AiSmsStrategyTemplate> aiRecordList = aiSmsStrategyTemplateMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort("created_at", Direction.DESC));

        List<String> data = aiRecordList.stream().map(AiSmsStrategyTemplate::getStrategyTemplateName).collect(Collectors.toList());

        return data.stream().distinct().collect(Collectors.toList());
    }

    /**
     * 查询交互式短信模板列表(全量)（交互式短信触发动作配置使用）
     * @return 交互式短信模板列表
     */
    public List<AiSmsStrategyTemplate> getAiSmsTemplates() {
        return aiSmsStrategyTemplateMapper.findAll();
    }
}