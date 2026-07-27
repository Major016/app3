package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.domain.ares.PlcCaseInfo;
import cn.caijiajia.collectionengine.domain.ares.PlcCaseInfoExample;
import cn.caijiajia.collectionengine.mapper.ares.PlcCaseInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * PlcCaseInfoService
 */
@Service
public class PlcCaseInfoService {

    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    
    /**
     * 根据uid获取信息
     * @param uid uid
     * @return PlcCaseInfo
     */
    public PlcCaseInfo getInfoByUid(String uid){
        PlcCaseInfoExample plcCaseInfoExample = new PlcCaseInfoExample();
        PlcCaseInfoExample.Criteria criteria = plcCaseInfoExample.createCriteria();
        criteria.andUidEqualTo(uid);
        List<PlcCaseInfo> plcCaseInfos = plcCaseInfoMapper.selectByExample(plcCaseInfoExample);
        if(CollectionUtils.isEmpty(plcCaseInfos)) return null;
        return plcCaseInfos.get(0);
    }
}
