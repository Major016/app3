package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.NotaryStatusEnum;
import cn.fintecher.fplms.common.enums.TimeLineSourceEnum;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.PlcNotaryInfo;
import cn.fintecher.fplms.entity.domain.PlcNotaryTimeline;
import cn.fintecher.fplms.service.repository.PlcNotaryTimelineRepository;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class NotaryTimelineService {

    @Autowired
    private PlcNotaryTimelineRepository plcNotaryTimelineRepository;


    public void insert(List<PlcNotaryInfo> notaryInfoList, String status, String showPage){
        List<PlcNotaryTimeline> notaryTimelineList = Lists.newArrayList();
        Date date = new Date();
        notaryInfoList.forEach(v -> {
            PlcNotaryTimeline notaryTimeline = new PlcNotaryTimeline();
            notaryTimeline.setBusinessNo(v.getBusinessNo());
            notaryTimeline.setSource(TimeLineSourceEnum.SHUHE.getCode());
            notaryTimeline.setEvent(status);
            notaryTimeline.setDescription(String.format(Constants.TIMELINE_DESC_FMORT, NotaryStatusEnum.valueOf(v.getStatus()).getDesc(), status));
            notaryTimeline.setShowPage(showPage);
            notaryTimeline.setOperatorId(0L);
            notaryTimeline.setCreatedAt(date);
            notaryTimeline.setUpdatedAt(date);
            notaryTimelineList.add(notaryTimeline);
        });
        plcNotaryTimelineRepository.saveAll(notaryTimelineList);
    }


}
