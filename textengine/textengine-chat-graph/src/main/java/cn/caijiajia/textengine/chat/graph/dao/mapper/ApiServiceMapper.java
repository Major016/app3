package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.ApiService;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * API服务注册表Mapper。
 *
 * @author AI
 * @date 2026-05-08
 */
@Mapper
public interface ApiServiceMapper extends BaseMapper<ApiService> {

    /**
     * 根据服务编码查询API服务定义
     *
     * @param serviceCode 服务唯一标识
     * @return API服务定义，不存在返回null
     */
    ApiService selectByServiceCode(@Param("serviceCode") String serviceCode);
}
