package cn.caijiajia.aresplus.application.dao;

import cn.caijiajia.aresplus.dto.enums.CallServiceType;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcAgentServiceMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcAgentService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * PlcAgentServiceDao
 */
@Component
public class PlcAgentServiceDao {

    @Autowired
    private PlcAgentServiceMapper plcAgentServiceMapper;
    /**
     * 根据账户ID列表查询对应的PlcAgentService信息。
     *
     * @param accountIds 账户ID的列表，用于查询的条件。
     * @return 返回一个PlcAgentService对象的列表，这些对象与提供的账户ID相关联。
     */
    public List<PlcAgentService> findByAccountIdIn(List<String> accountIds){
        Condition<PlcAgentService> agentServiceCondition = new Condition<>(PlcAgentService.class);
        agentServiceCondition.and().andIn(PlcAgentService::getAccountId, accountIds);
        return plcAgentServiceMapper.findAllByCondition(agentServiceCondition);
    }
    /**
     * 根据服务类型和用户标识查询PlcAgentService列表。
     *
     * @param CallServiceType 调用服务的类型，用于筛选服务。
     * @param isUser 是否为用户标识，用于区分服务是属于用户还是系统等其他类型。
     * @return 返回符合条件的PlcAgentService列表。
     */
    public List<PlcAgentService> findByCallServiceAndIsUser(String CallServiceType, int isUser){
        Condition<PlcAgentService> agentServiceCondition = new Condition<>(PlcAgentService.class);
        agentServiceCondition.and().andEqual(PlcAgentService::getCallService, CallServiceType)
                .andEqual(PlcAgentService::getIsUse, isUser);
        return plcAgentServiceMapper.findAllByCondition(agentServiceCondition);
    }

}
