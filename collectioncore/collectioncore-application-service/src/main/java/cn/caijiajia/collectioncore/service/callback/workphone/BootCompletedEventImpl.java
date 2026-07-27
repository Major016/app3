package cn.caijiajia.collectioncore.service.callback.workphone;

import cn.caijiajia.collectioncore.common.req.WorkPhoneShutdownOrRestartBackReq;
import cn.caijiajia.collectioncore.config.structmap.WorkPhoneShutdownOrRestartRecordStructMapper;
import cn.caijiajia.collectioncore.domain.bo.ShutdownOrRestartResultMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneShutdownOrRestartRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneShutdownOrRestartRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author admin 开关机事件
 */
@Service
@Slf4j
public class BootCompletedEventImpl implements WorkPhoneCallBackEvent{

    @Resource
    private WorkPhoneShutdownOrRestartRecordMapper restartRecordMapper;

    @Resource
    private WorkPhoneShutdownOrRestartRecordStructMapper shutdownOrRestartRecordStructMapper;

    @Resource
    private WorkPhoneProducer workPhoneProducer;

    @Override
    public void deal(String messageBody) {
        WorkPhoneShutdownOrRestartBackReq workPhoneShutdownOrRestartBackReq = JSON.parseObject(messageBody, WorkPhoneShutdownOrRestartBackReq.class);
        if(workPhoneShutdownOrRestartBackReq.getTaskId()!=null){
            Condition<WorkPhoneShutdownOrRestartRecord> condition =new Condition<>(WorkPhoneShutdownOrRestartRecord.class);
            condition.and().andEqual(WorkPhoneShutdownOrRestartRecord::getTaskId,workPhoneShutdownOrRestartBackReq.getTaskId());
            WorkPhoneShutdownOrRestartRecord recordMapperOne = restartRecordMapper.findOne(condition);
            WorkPhoneShutdownOrRestartRecord shutdownOrRestartRecord = shutdownOrRestartRecordStructMapper.mapShutdownOrRestartRecord(workPhoneShutdownOrRestartBackReq);
            //不为空去更新
            if(recordMapperOne!=null){
                shutdownOrRestartRecord.setBizId(recordMapperOne.getBizId());
                shutdownOrRestartRecord.setUpdatedAt(new Date());
                shutdownOrRestartRecord.setId(recordMapperOne.getId());
                restartRecordMapper.updateByPrimaryKey(shutdownOrRestartRecord);
            }else{
                restartRecordMapper.save(shutdownOrRestartRecord);
            }
            ShutdownOrRestartResultMsg shutdownOrRestartResultMsg=new ShutdownOrRestartResultMsg();
            shutdownOrRestartResultMsg.setBizId(recordMapperOne.getBizId());
            if("SUCCESS".equals(workPhoneShutdownOrRestartBackReq.getStatus())){
                if(workPhoneShutdownOrRestartBackReq.getRebootReason().equals("reboot")||(workPhoneShutdownOrRestartBackReq.getRebootReason().equals("shutdown"))){
                    shutdownOrRestartResultMsg.setStatus("SUCCESS");
                }
            }else {
                shutdownOrRestartResultMsg.setStatus("FAILED");
            }
            workPhoneProducer.sendShutdownOrRestartResult(shutdownOrRestartResultMsg);
        }else {
            //为空的话直接插入数据库 不做消息处理
            WorkPhoneShutdownOrRestartRecord shutdownOrRestartRecord = shutdownOrRestartRecordStructMapper.mapShutdownOrRestartRecord(workPhoneShutdownOrRestartBackReq);
            restartRecordMapper.save(shutdownOrRestartRecord);
        }
    }
}
