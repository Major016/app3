package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.ConstantConfigMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.ConstantConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * ConstantConfigDAO
 *
 * @author shijianpeng
 */
public interface ConstantConfigDAO extends ConstantConfigMapper {

    /**
     * 根据父级Code查询
     *
     * @param parentParamCode 父级Code
     * @return List<ConstantConfig>
     */
    List<ConstantConfig> selectByParentParamCode(@Param("parentParamCode") String parentParamCode);

}
