package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.dao.pojo.ApiService;

import java.util.List;

/**
 * API服务元数据查询服务。
 * <p>
 * 提供API服务定义的查询和YAML配置解析能力，供引擎层和管理后台调用。
 *
 * @author AI
 * @date 2026-05-08
 */
public interface ApiServiceQueryService {

    /**
     * 根据服务编码查询API服务定义。
     *
     * @param serviceCode 服务唯一标识
     * @return API服务实体，不存在返回null
     */
    ApiService getByServiceCode(String serviceCode);

    /**
     * 根据服务编码查询并解析YAML配置为结构化对象。
     *
     * @param serviceCode 服务唯一标识
     * @return 解析后的配置DTO，不存在返回null
     */
    ApiServiceConfigDTO getConfigByServiceCode(String serviceCode);

    /**
     * 查询所有API服务定义列表。
     *
     * @return API服务列表
     */
    List<ApiService> listAll();

    /**
     * 按业务域查询API服务定义列表。
     *
     * @param bizDomain 业务域
     * @return 匹配的API服务列表
     */
    List<ApiService> listByBizDomain(String bizDomain);

    /**
     * 解析API服务YAML配置原文为结构化对象。
     *
     * @param yamlContent YAML配置原文
     * @return 解析后的配置DTO
     * @throws IllegalArgumentException YAML格式不合法时抛出
     */
    ApiServiceConfigDTO parseConfig(String yamlContent);

    /**
     * 校验API服务YAML配置合法性。
     * <p>
     * 校验规则：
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
    List<String> validateConfig(String yamlContent);
}
