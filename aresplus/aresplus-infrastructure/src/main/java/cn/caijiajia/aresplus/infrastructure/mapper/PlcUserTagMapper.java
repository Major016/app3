package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserTag;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PlcUserTagMapper extends BaseMapper<PlcUserTag> {

    /**
     * selectEffectiveName
     *
     * @param tenantCode
     * @return List<String>
     */
    List<String> selectEffectiveName(@Param("tenantCode") String tenantCode);

}