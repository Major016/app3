package cn.caijiajia.aresplus.application.service;


import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.callassist.common.vo.CallAssistResultVo;
import cn.caijiajia.callassist.common.vo.CallAssistVo;
import cn.caijiajia.callassist.feignclient.CallAssistFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.UUID;


/**
 * The type Call assist service.
 */
@Service
@Slf4j
public class CallAssistService {

    @Autowired
    private CallAssistFeignClient callAssistFeignClient;


    /**
     * Call assist control call assist result vo.
     *
     * @param uid         the uid
     * @param phone       the phone
     * @param userName    the user name
     * @param boundScenes the bound scenes
     * @param paramMap    the param map
     * @return the call assist result vo
     */
    public CallAssistResultVo callAssistControl(String uid,String phone,String userName,String boundScenes,Map<String,Object> paramMap) {
        CallAssistVo req = CallAssistVo.builder()
                .bizSerial(UUID.randomUUID().toString())
                .phone(phone)
                .uid(uid)
                .operator(userName)
                .outBoundTime(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2))
                .outBoundScenes(boundScenes)
                .bizCode("postLoan_"+boundScenes)
                .extendInfo(paramMap)
                .build();
        // 调用呼叫辅助服务
        return callAssistFeignClient.outBoundAssistV2(req);

    }


}
