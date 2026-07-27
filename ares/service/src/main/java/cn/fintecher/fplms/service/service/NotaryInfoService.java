package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.NotaryStatusEnum;
import cn.fintecher.fplms.entity.domain.PlcNotaryInfo;
import cn.fintecher.fplms.service.repository.PlcNotaryInfoRepository;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotaryInfoService {

    @Autowired
    private NotaryTimelineService notaryTimelineService;
    @Autowired
    private PlcNotaryInfoRepository plcNotaryInfoRepository;

    public void caseClose(List orderNoList){
        List<PlcNotaryInfo> notaryInfoList = plcNotaryInfoRepository.findByOrderNoInAndStatusNotIn(orderNoList,
                Lists.newArrayList(NotaryStatusEnum.FAIL.getCode(),
                        NotaryStatusEnum.CASE_CLOSED.getCode(),
                        NotaryStatusEnum.CANCEL.getCode()));
        if (CollectionUtils.isNotEmpty(notaryInfoList)) {
            notaryTimelineService.insert(notaryInfoList, NotaryStatusEnum.CASE_CLOSED.getDesc(),
                    NotaryStatusEnum.CASE_CLOSED.getShowPage());
            List<Long> ids = notaryInfoList.stream().map(PlcNotaryInfo::getId).collect(Collectors.toList());
            plcNotaryInfoRepository.caseClose(ids);
        }
    }




}
