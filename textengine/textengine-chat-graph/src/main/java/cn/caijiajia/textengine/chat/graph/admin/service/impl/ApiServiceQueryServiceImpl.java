package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.admin.parse.ApiServiceConfigParser;
import cn.caijiajia.textengine.chat.graph.admin.service.ApiServiceQueryService;
import cn.caijiajia.textengine.chat.graph.dao.mapper.ApiServiceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.ApiService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * API服务元数据查询服务实现。
 * <p>
 * 提供API服务的CRUD查询和YAML配置解析能力。
 *
 * @author AI
 * @date 2026-05-08
 */
@Service
public class ApiServiceQueryServiceImpl implements ApiServiceQueryService {

    /**
     * API服务 Mapper，用于查询API服务定义表。
     */
    @Autowired
    private ApiServiceMapper apiServiceMapper;

    /**
     * 根据服务编码查询API服务定义。
     * <p>
     * 当前未实现，预留为调用 Mapper 的 findByServiceCode 查询。
     *
     * @param serviceCode 服务唯一标识
     * @return API服务实体，不存在返回null
     */
    @Override
    public ApiService getByServiceCode(String serviceCode) {
        return apiServiceMapper.selectByServiceCode(serviceCode);
    }

    /**
     * 根据服务编码查询并解析YAML配置为结构化对象。
     * <p>
     * 当前未实现，预留为：查询API服务 → 读取 config_content → 通过 SnakeYAML 解析。
     *
     * @param serviceCode 服务唯一标识
     * @return 解析后的配置DTO，不存在返回null
     */
    @Override
    public ApiServiceConfigDTO getConfigByServiceCode(String serviceCode) {
        ApiService apiService = apiServiceMapper.selectByServiceCode(serviceCode);
        if (apiService == null || StringUtils.isBlank(apiService.getConfigContent())) {
            return null;
        }
        return ApiServiceConfigParser.parse(apiService.getConfigContent());
    }

    /**
     * 查询所有API服务定义列表。
     * <p>
     * 当前未实现，预留为调用 Mapper 的 selectList 全量查询。
     *
     * @return API服务列表
     */
    @Override
    public List<ApiService> listAll() {
        return apiServiceMapper.findAll();
    }

    /**
     * 按业务域查询API服务定义列表。
     * <p>
     * 当前未实现，预留为按 bizDomain 字段筛选查询。
     *
     * @param bizDomain 业务域
     * @return 匹配的API服务列表
     */
    @Override
    public List<ApiService> listByBizDomain(String bizDomain) {
        if (StringUtils.isBlank(bizDomain)) {
            return Collections.emptyList();
        }
        Condition<ApiService> condition = new Condition<>(ApiService.class);
        condition.and().andEqual(ApiService::getBizDomain, bizDomain);
        return apiServiceMapper.findAllByCondition(condition);
    }

    /**
     * 解析API服务YAML配置原文为结构化对象。
     * <p>
     * 当前未实现，预留为使用 SnakeYAML 解析并映射为 ApiServiceConfigDTO。
     *
     * @param yamlContent YAML配置原文
     * @return 解析后的配置DTO
     * @throws IllegalArgumentException YAML格式不合法时抛出
     */
    @Override
    public ApiServiceConfigDTO parseConfig(String yamlContent) {
        return ApiServiceConfigParser.parse(yamlContent);
    }

    /**
     * 校验API服务YAML配置合法性。
     * <p>
     * 当前未实现，预留的校验规则为：
     * <ul>
     *   <li>YAML格式可解析</li>
     *   <li>code不为空</li>
     *   <li>method必须为GET或POST</li>
     *   <li>url不为空</li>
     * </ul>
     *
     * @param yamlContent YAML配置原文
     * @return 校验错误列表，为空表示校验通过
     */
    @Override
    public List<String> validateConfig(String yamlContent) {
        return ApiServiceConfigParser.validate(yamlContent);
    }
}
