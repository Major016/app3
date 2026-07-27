package cn.caijiajia.aresjob.repository;

import cn.caijiajia.aresjob.ares.domain.PlcConstantConfig;
import cn.caijiajia.aresjob.ares.mapper.PlcConstantConfigMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class ConstantConfigRepository {

    @Resource
    private PlcConstantConfigMapper plcConstantConfigMapper;

    public PlcConstantConfig queryConstantConfigInboundDay(){
        Condition<PlcConstantConfig> condition = new Condition<>(PlcConstantConfig.class);
        condition.and()
                .andEqual(PlcConstantConfig::getParamStatus, "1")
                .andEqual(PlcConstantConfig::getParamCode,"inboundTagDay");
        return plcConstantConfigMapper.findSingle(condition);
    }

    /**
     * 根据参数名称和父参数编码查询常量配置
     *
     * @param paramName       参数名
     * @param parentParamCode 父级Code
     * @return PlcConstantConfig
     */
    public PlcConstantConfig findByParamNameAndParentParamCode(String paramName, String parentParamCode) {
        Condition<PlcConstantConfig> condition = new Condition<>(PlcConstantConfig.class);
        condition.and().andEqual(PlcConstantConfig::getParentParamCode, parentParamCode)
                .andEqual(PlcConstantConfig::getParamName, paramName);
        return plcConstantConfigMapper.findOne(condition);
    }

    public String findParamNameByCode(String handLevel) {
        return plcConstantConfigMapper.queryParamNameByCode(handLevel);
    }

    public List<PlcConstantConfig> queryConstantByParam(String paramCode, String paramName,
                                                     String parentParamCode, Integer paramStatus){

        List<PlcConstantConfig> constantConfigs = plcConstantConfigMapper.queryConstantByParam(paramCode,paramName, parentParamCode, paramStatus);
        return constantConfigs;
    }

    /**
     * 根据父参数集合查询常量配置
     * @return
     */
    public List<PlcConstantConfig> queryConstantInParentParam(List<PlcConstantConfig> constantConfigs){
        List<String> stringList =
                constantConfigs.stream().map(PlcConstantConfig::getParamCode).collect(Collectors.toList());

        Condition<PlcConstantConfig> condition = new Condition<>(PlcConstantConfig.class);
        condition.and().andIn(PlcConstantConfig::getParentParamCode, stringList);

        List<PlcConstantConfig> response = plcConstantConfigMapper.findAllByCondition(condition);
        return response;
    }

    public long ifExistParam(String userType) {
        Condition<PlcConstantConfig> condition = new Condition<>(PlcConstantConfig.class);
        condition.and()
                .andEqual(PlcConstantConfig::getParamCode, userType);
        return plcConstantConfigMapper.countByCondition(condition);
    }
}
