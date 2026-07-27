package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.mapper.PlcRecommendScoreInfoMapper;
import cn.caijiajia.aresjob.model.PlcRecommendScoreInfoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlcRecommendScoreInfoService {

    @Autowired
    PlcRecommendScoreInfoMapper plcRecommendScoreInfoMapper;

    public List<String> findMaxScoreCase(String batchNo, Long handleId, Long overdueDay) {
        return plcRecommendScoreInfoMapper.findMaxScoreCase(batchNo, handleId, overdueDay);
    }

    public void updateStautsByCollectorId(Long handleId, Long overdueDays) {
        plcRecommendScoreInfoMapper.updateStautsByCollectorId(handleId, overdueDays);
    }

    public void updateStautsByCaseNumber(String caseNumber) {
        plcRecommendScoreInfoMapper.updateStautsByCaseNumber(caseNumber);
    }

    public List<PlcRecommendScoreInfoDTO> findMaxCountUser(String batchNo, List<Long> handleIds, Long overdueDays) {
        return plcRecommendScoreInfoMapper.findMaxCountUser(batchNo, handleIds, overdueDays);
    }
}
