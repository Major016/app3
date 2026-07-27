package cn.caijiajia.aresplus.application.service.notary;

import cn.caijiajia.aresplus.dto.enums.TimeLineSourceEnum;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcNotaryTimelineMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNotaryTimeline;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotaryTimelineService {

    @Autowired
    private PlcNotaryTimelineMapper plcNotaryTimelineMapper;

    void insertTimeLine(String businessNo, String event, String description, String showPage, Long operatorId){
        PlcNotaryTimeline notaryTimeline = new PlcNotaryTimeline();
        notaryTimeline.setBusinessNo(businessNo);
        notaryTimeline.setSource(TimeLineSourceEnum.SHUHE.getCode());
        notaryTimeline.setEvent(event);
        notaryTimeline.setDescription(description);
        notaryTimeline.setShowPage(showPage);
        notaryTimeline.setOperatorId(operatorId);
        plcNotaryTimelineMapper.insertSelective(notaryTimeline);
    }





}
