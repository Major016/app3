package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcNotaryInfo;
import cn.caijiajia.aresjob.ares.domain.PlcNotaryInfoExample;
import cn.caijiajia.aresjob.ares.domain.PlcNotaryTimeline;
import cn.caijiajia.aresjob.ares.mapper.PlcNotaryInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcNotaryTimelineMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.enums.NotaryStatusEnum;
import cn.caijiajia.aresjob.enums.TimeLineSourceEnum;
import cn.caijiajia.aresplus.dto.req.notary.NotaryApplyCancelRequest;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 公证申请阶段撤销
 */
@Service
@Slf4j
public class NotaryApplyExpiredService {

    @Autowired
    private PlcNotaryInfoMapper plcNotaryInfoMapper;

    @Autowired
    private PlcNotaryTimelineMapper plcNotaryTimelineMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;


    public void execute() {
        Integer limit = configs.getAresNotaryLimit();
        List<PlcNotaryInfo> plcNotaryInfos = plcNotaryInfoMapper.selectByStatusAndApplyExpireAt(NotaryStatusEnum.APPLY_NOT_COMPLETED.getCode(), limit);
        log.info("开始公证过期job {}", plcNotaryInfos.size());
        if (CollectionUtils.isNotEmpty(plcNotaryInfos)) {
            List<PlcNotaryTimeline> timelineList = Lists.newArrayList();
            plcNotaryInfos.forEach(v -> {
                PlcNotaryTimeline plcNotaryTimeline = new PlcNotaryTimeline();
                plcNotaryTimeline.setBusinessNo(v.getBusinessNo());
                plcNotaryTimeline.setDescription(String.format(Constants.TIMELINE_DESC_FMORT, NotaryStatusEnum.valueOf(v.getStatus()).getDesc(), NotaryStatusEnum.CANCEL.getDesc()));
                plcNotaryTimeline.setEvent(NotaryStatusEnum.CANCEL.getDesc());
                plcNotaryTimeline.setOperatorId(Constants.SYSTEM_ID);
                plcNotaryTimeline.setShowPage(NotaryStatusEnum.CANCEL.getShowPage());
                plcNotaryTimeline.setSource(TimeLineSourceEnum.SHUHE.getCode());
                timelineList.add(plcNotaryTimeline);
                //调用速猿过期接口
                try {
                    aresPlusFeignClient.notaryApplyCancel(new NotaryApplyCancelRequest(v.getApplyBusId()));
                }catch (Exception e){
                    log.error("公证申请过期异常，busid:{} ", v.getApplyBusId(), e);
                }
            });
            plcNotaryTimelineMapper.batchInsert(timelineList);
            PlcNotaryInfoExample notaryInfoExample = new PlcNotaryInfoExample();
            List<Long> ids = plcNotaryInfos.stream().map(PlcNotaryInfo::getId).collect(Collectors.toList());
            notaryInfoExample.createCriteria().andIdIn(ids);
            PlcNotaryInfo plcNotaryInfo = new PlcNotaryInfo();
            plcNotaryInfo.setStatus(NotaryStatusEnum.CANCEL.getCode());
            plcNotaryInfo.setUpdatedAt(new Date());
            plcNotaryInfo.setRemark(Constants.AUTO_CANCEL);
            plcNotaryInfoMapper.updateByExampleSelective(plcNotaryInfo, notaryInfoExample);
        }
        log.info("完成公证过期job");
    }


    public void executeStop() {
        log.info("开始公证停催job");
        aresPlusFeignClient.stopCall();
        log.info("完成公证停催job");

    }
}
