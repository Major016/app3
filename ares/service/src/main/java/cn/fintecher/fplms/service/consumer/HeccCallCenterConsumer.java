package cn.fintecher.fplms.service.consumer;

import cn.caijiajia.cdr.domain.audio.AudioRecordBo;
import cn.caijiajia.cdr.domain.call.CallRecordBo;
import cn.fintecher.fplms.common.bo.HeccCallAudioReturnBo;
import cn.fintecher.fplms.common.bo.HeccCallResultReturnBo;
import cn.fintecher.fplms.service.converter.HeccCallAudioReturnConverter;
import cn.fintecher.fplms.service.converter.HeccCallResultReturnConverter;
import cn.fintecher.fplms.service.service.HeccCallDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * 自研呼叫中心监听类
 *
 * @ClassName HeccCallCenterConsumer
 * @Author liuyafei
 * @Date 2025/7/7 20:06
 * @Version 1.0
 */
@Slf4j
@Component
public class HeccCallCenterConsumer {

    @Autowired
    HeccCallAudioReturnConverter heccCallAudioReturnConverter;
    @Autowired
    HeccCallResultReturnConverter heccCallResultReturnConverter;

    @Autowired
    HeccCallDataService heccCallDataService;
    /**
     * 接收呼叫中心话务消息
     *
     * @param callRecordBo callRecordBo
     */
    public void receiveCallCallback(@Payload CallRecordBo callRecordBo){
        HeccCallResultReturnBo callResultReturnBo =heccCallResultReturnConverter.callRecordBo2ResultBo(callRecordBo);
        log.info("接收到呼叫中心话务消息,callUuid:{}",callRecordBo.getCallUuid());
        try{
            Thread.sleep(800);
            heccCallDataService.saveCallResultReturn(callResultReturnBo);
        }catch (Exception e){
            log.warn("获取录音数据失败:{}",callRecordBo,e);
        }


    }

    /**
     * 接收录音消息
     *
     * @param audioRecordBo audioRecordBo
     */
    public void receiveAudioCallback(@Payload AudioRecordBo audioRecordBo) {
        log.info("接收到录音消息:{}",audioRecordBo);
        HeccCallAudioReturnBo callAudioReturnBo =heccCallAudioReturnConverter.audioRecordBo2ResultBo(audioRecordBo);
        try{
            Thread.sleep(1200);
            heccCallDataService.saveCallAudioReturn(callAudioReturnBo);
        }catch (Exception e){
            log.warn("获取录音文件失败:{}",callAudioReturnBo,e);
        }

    }
}
