package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CallCenter;
import cn.fintecher.fplms.entity.domain.QCallCenter;
import cn.fintecher.fplms.service.repository.CallCenterRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service("callCenterService")
public class CallCenterService {

    @Autowired
    private CallCenterRepository callCenterRepository;

    /**获取通话录音URL
     * @param callId
     * @return
     */
    public String getCallUrl(String callId) {
        Optional<CallCenter> callCenterOptional = callCenterRepository.findOne(QCallCenter.callCenter.callId.eq(callId));
        if (callCenterOptional.isPresent()) {
            CallCenter callCenter = callCenterOptional.get();
            String callUrl = callCenter.getRecordFile();
            if(StringUtils.isNotEmpty(callUrl)){
                return callUrl;
            }else{
                return "";
            }
        } else {
            return "";
        }
    }
}
