package cn.caijiajia.aresjob.repository;


import cn.caijiajia.aresjob.ares.domain.PlcRole;
import cn.caijiajia.aresjob.ares.domain.PlcRoleExample;
import cn.caijiajia.aresjob.ares.mapper.PlcRoleMapper;
import cn.caijiajia.aresjob.enums.CommonState;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class PlcRoleRepository {

    @Resource
    private PlcRoleMapper plcRoleMapper;


    public List<PlcRole> findByIds(List<Long> ids){
        PlcRoleExample example = new PlcRoleExample();
        example.createCriteria().andIdIn(ids).andRoleStatusEqualTo(CommonState.ENABLED.name());
        return plcRoleMapper.selectByExample(example);
    }


}

