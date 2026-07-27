package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.req.callbox.RecordReq;
import cn.caijiajia.collection.mapper.AvayaRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用于callbox获取通话时长
 * Created by wuhao on 2018/04/16.
 */
@RestController
@RequestMapping(value = "/callbox")
public class CallboxController {

    @Autowired
    AvayaRecordMapper recordMapper;

    /**
     * 获取时长
     *
     * @return
     * @throws Exception
     */
    @RequestMapping(value = "/duration/{callId}/{called}/{agentId}", method = RequestMethod.GET)
    public Object getDuration(@PathVariable("callId") String callId,
                             @PathVariable("called") String called,
                             @PathVariable("agentId") String agentId) {
        return recordMapper.getDuration(callId, called, agentId);
    }

    /**
     * 批量获取
     * @param conditons
     * @return
     */
    @RequestMapping(value = "/durations", method = RequestMethod.POST)
    public List listDurations(@RequestBody @Validated List<RecordReq> conditons) {
        if (CollectionUtils.isEmpty(conditons)) {
            return null;
        }
        return recordMapper.listDurations(conditons);
    }

}
