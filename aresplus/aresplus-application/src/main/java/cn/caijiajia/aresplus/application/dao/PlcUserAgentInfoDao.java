package cn.caijiajia.aresplus.application.dao;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserAgentInfoMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserAgentInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * PlcUserAgentInfoDao
 */
@Component
public class PlcUserAgentInfoDao {

    @Autowired
    private PlcUserAgentInfoMapper plcUserAgentInfoMapper;

    /**
     * 根据删除状态和用户ID列表查询用户代理信息。
     *
     * @param deleteStatus 删除状态，用于筛选记录是否被删除。
     * @param ids 用户ID列表，用于筛选特定用户的代理信息。
     * @return 返回一个PlcUserAgentInfo类型的列表，包含符合删除状态和用户ID条件的所有记录。
     */
    public List<PlcUserAgentInfo> findByDeleteStatusAndUserIdIn(int deleteStatus, List<Long> ids){
        Condition<PlcUserAgentInfo> UserAgentInfoCondition = new Condition<>(PlcUserAgentInfo.class);
        UserAgentInfoCondition.and().andEqual(PlcUserAgentInfo::getDeleteStatus, deleteStatus).andIn(PlcUserAgentInfo::getUserId, ids);
        return plcUserAgentInfoMapper.findAllByCondition(UserAgentInfoCondition);
    }

}
