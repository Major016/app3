package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.infrastructure.pojo.ConstantConfig;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PlcConstantConfigMapper extends BaseMapper<ConstantConfig> {

    @Select(value = "SELECT param_name from plc_constant_config where param_status=1 and param_code= #{handLevel} ")
    String queryParamNameByCode(@Param("handLevel") String handLevel);

    @Select(value = "SELECT param_value from plc_constant_config where param_status=1 and param_code= #{paramCode} ")
    String queryParamValueByCode(@Param("paramCode") String paramCode);

    List<ConstantConfig> queryConstantByParam(@Param("paramCode") String paramCode, @Param("paramName")  String paramName,
                                              @Param("parentParamCode")  String parentParamCode,
                                              @Param("paramStatus")  Integer paramStatus);


    List<QueueRuleCodeVo> queryQueueRuleCodeByRuleCodeGroup();

    List<ConstantConfig> findByParentParamCodeList(@Param("parentParamCodeList") List<String> parentParamCodeList);

    List<ConstantConfig> findByParamCodeList(@Param("handLevels") List<String> handLevels);



    List<ConstantConfig> findByParentParamCode(@Param("parentParamCode") String parentParamCode) ;
}