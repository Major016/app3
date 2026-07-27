package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.entity.domain.CallCenter;
import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.entity.domain.QCaseFollowupRecord;
import cn.fintecher.fplms.service.model.response.CallCenterBackResponse;
import cn.fintecher.fplms.service.repository.CallCenterRepository;
import cn.fintecher.fplms.service.repository.CaseFollowupRecordRepository;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @program: zd-server
 * @author: caopu
 * @create: 2020-12-23 14:49
 **/
@RestController
@RequestMapping("/api/CallCenterController")
@Api(value = "呼叫中心相关接口")
public class CallCenterController {
    private static final Logger logger = LoggerFactory.getLogger(CallCenterController.class);

    @Autowired
    private CallCenterRepository callCenterRepository;
    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    /**
     * @Description:获取呼叫明细
     */
    @PostMapping("/callBack")
    @ApiOperation(value = "获取推送的呼叫明细", notes = "获取推送的呼叫明细")
    public ResponseEntity callBack(@RequestBody String json,HttpServletRequest request)  {
        logger.info("callback--呼叫中心传入的明细信息：{}", json);
        CallCenterBackResponse callCenterBackResponse = JSON.parseObject(json, CallCenterBackResponse.class);
        CallCenter callCenter = new CallCenter();
        callCenter.setCreateTime(new Date());
        callCenter.setTimeCreated(new Date());
        callCenter.setTimeModified(new Date());
        BeanUtils.copyProperties(callCenterBackResponse,callCenter);

        String callId = callCenterBackResponse.getCallId();
        Optional<CaseFollowupRecord> caseFollowupRecordOptional = caseFollowupRecordRepository.findOne(QCaseFollowupRecord.caseFollowupRecord.callId.eq(callId));
        if(caseFollowupRecordOptional.isPresent()){
            callCenter.setCaseFollowupRecord(caseFollowupRecordOptional.get());
        }

        callCenterRepository.save(callCenter);
        Map<String,String> resultMap = new HashMap<>();
        resultMap.put("resultCode","0");
        resultMap.put("resultMsg","success");
        return ResponseEntity.ok().body(resultMap);
    }
}
