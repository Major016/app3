package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcSystemParam;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * PlcSystemParamMapper
 *
 * @author atsjp
 */
@Component
@Mapper
public interface PlcSystemParamMapper extends BaseMapper<PlcSystemParam> {
    /**
     * 根据code查询Value
     *
     * @param paramCode paramCode
     * @return paramValue
     */
    String findParamValueByParamCode(@Param("paramCode") String paramCode);

    /**
     * 根据code查询Value
     *
     * @param paramCodeList paramCodeList
     * @param paramStatus paramStatus
     * @return List<PlcSystemParam>
     */
    List<PlcSystemParam> selectSimpleByParamCode(@Param("paramCodeList") List<String> paramCodeList, @Param("paramStatus") String paramStatus);
}