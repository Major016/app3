package cn.caijiajia.collectionengine.mapper.adbrealtime;

import cn.caijiajia.collectionengine.domain.adbrealtime.DsaresAresPlcUser;
import cn.caijiajia.collectionengine.domain.adbrealtime.DsaresAresPlcUserExample;
import cn.caijiajia.collectionengine.dto.UserMonitorResponse;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DsaresAresPlcUserExtendMapper extends DsaresAresPlcUserMapper {

    //根据条件查询所有的经办id
    List<UserMonitorResponse> queryByConditions(@Param("jobMarkets") List<String> jobMarkets, @Param("departments") List<Long> departments, @Param("realName") String realName);
}