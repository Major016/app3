package cn.caijiajia.collection.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collection.ares.PlcAsrPushRecord;
import cn.caijiajia.collection.ares.domain.PlcCallRecord;
import cn.caijiajia.collection.ares.mapper.PlcAsrPushRecordMapper;
import cn.caijiajia.collection.ares.mapper.PlcCallRecordMapper;
import cn.caijiajia.collection.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.collection.bo.AsrCompletedBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.feign.CollectioncoreClient;
import cn.caijiajia.collectioncore.common.req.AsrTextReq;
import cn.caijiajia.collectioncore.common.resp.AsrText;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.kafka.api.MQProducer;
import cn.caijiajia.kafka.api.Msg;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.Charsets;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * asr 服务
 */
@Service
@Slf4j
public class AsrService {


    @Autowired
    private PlcCallRecordMapper plcCallRecordMapper;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private Configs configs;
    @Autowired
    private CollectioncoreClient collectioncoreClient;
    @Autowired
    private OssService ossService;
    @Value("${workphone.callrecords.oss.bucketName}")
    private String bucketName;
    @Autowired
    private PlcAsrPushRecordMapper plcAsrPushRecordMapper;

    private static final String SOURCE = "workPhone";

    private static final String TEL_SERVICE = "aochuang";

    private static final String SUFFIX = ".json";

    private static final String PATH = "asr/record";

    @Autowired
    private MQProducer producer;

    /**
     * 处理ASR（自动语音识别）完成的消息
     * 当ASR流程成功完成时，该方法被调用，用于进一步处理识别结果
     *
     * @param message 包含ASR完成相关信息的对象，用于后续处理
     */
    public void receiveAsrCompleted(AsrCompletedBo message) {
        try{

            //根据source判断是哪一个asr服务完成
            PlcCallRecord plcCallRecord = null;
            if(SOURCE.equals(message.getSource())){
                plcCallRecord = plcCallRecordMapper.selectByCallUuid(message.getQualitySourceKey());
            }else{
                plcCallRecord = plcCallRecordMapper.selectByCallId(message.getQualitySourceKey());
            }
            if(plcCallRecord==null){
                log.warn("plcCallRecord is null,asrCompleted:{}",message);
                return;
            }
            if(StringUtils.isBlank(plcCallRecord.getCaseNumber())){
                log.warn("plcCallRecord caseNumber is null,asrCompleted:{}",message);
                return;
            }
            //校验目录是否存在
            checkMkdir(CollectionConstants.TMP_ASR_FOLDER);
            //获取asr记录
            PlcAsrPushRecord plcAsrPushRecord = new PlcAsrPushRecord();
            plcAsrPushRecord.setCallId(plcCallRecord.getCallId());
            plcAsrPushRecord.setSource(message.getSource());
            plcAsrPushRecord.setUid(plcCaseInfoMapper.getCaseUid(plcCallRecord.getCaseNumber()));
            plcAsrPushRecord.setCaseId(plcCallRecord.getCaseNumber());
            String relationId="-";
            if(plcCallRecord.getContId()!=null){
                relationId=plcCallRecord.getContId().toString();
            }
            plcAsrPushRecord.setRelationId(relationId);
            plcAsrPushRecord.setPhoneCircuitPrefix(plcCallRecord.getPhoneCircuitPrefix());
            if(StringUtils.isBlank(plcCallRecord.getPhoneCircuitPrefix())){
                plcAsrPushRecord.setPhoneCircuitPrefix("-");
            }
            plcAsrPushRecord.setSocialRelations(plcCallRecord.getSocialRelations());
            if(StringUtils.isBlank(plcCallRecord.getSocialRelations())){
                plcAsrPushRecord.setSocialRelations("-");
            }
            plcAsrPushRecord.setRecordFileUrl(configs.getCallRecordUrlBucket().get(plcCallRecord.getTelService())+":"+plcCallRecord.getRecordFileUrl());
            plcAsrPushRecord.setStatus(0);
            String talkLength=plcCallRecord.getTalkLength();
            if(StringUtils.isBlank(talkLength)){
                plcAsrPushRecord.setTalkLength(0);
            }else{
                plcAsrPushRecord.setTalkLength(Integer.parseInt(talkLength));
            }

            AsrTextReq asrTextReq = new AsrTextReq();
            asrTextReq.setCallId(plcCallRecord.getCallId());
            if(TEL_SERVICE.equals(plcCallRecord.getTelService())){
                asrTextReq.setCallType(SOURCE);
            }else{
                asrTextReq.setCallType(plcCallRecord.getTelService());
            }
            ResultDto<List<AsrText>> result = collectioncoreClient.asrTextResult(asrTextReq);
            if(result.getCode()!=200|| CollectionUtils.isEmpty(result.getData())){
                return;
            }
            String fileName = IdUtil.fastSimpleUUID()+"-asr-"+result.getData().size()+SUFFIX;
            File jsonFile = new File(CollectionConstants.TMP_ASR_FOLDER+"/"+fileName);

            FileUtil.writeUtf8String(JSONUtil.toJsonStr(result.getData()),jsonFile);
            ossService.uploadFile(bucketName,PATH,jsonFile);
            //生成录音地址：
            plcAsrPushRecord.setAudioTranslationUrl(bucketName+":"+PATH+"/"+fileName);
            plcAsrPushRecordMapper.insertSelective(plcAsrPushRecord);
            FileUtil.del(jsonFile);
        }catch (Exception e){
            log.warn("asrCompleted error:{}",message,e);
        }


    }

    /**
     * Execute.
     *
     * @param externalData the external data
     */
    public void execute(String externalData){
        int num = 2000;
        if(StringUtils.isNotEmpty(externalData)){
            num = Integer.parseInt(externalData);
        }
        try{
            String batchNo = IdUtil.fastSimpleUUID();
            List<PlcAsrPushRecord> list = plcAsrPushRecordMapper.selectByLimit(Long.valueOf(num+""));
            if(CollectionUtils.isEmpty(list)){
                return;
            }
            //校验目录是否存在
            checkMkdir(CollectionConstants.TMP_ASR_FOLDER);

            String fileName = IdUtil.fastSimpleUUID()+"-record-"+list.size()+SUFFIX;
            File jsonFile = new File(CollectionConstants.TMP_ASR_FOLDER+"/"+fileName);
            FileUtil.writeUtf8String(JSONUtil.toJsonStr(list),jsonFile);
            ossService.uploadFile(bucketName,PATH,jsonFile);
            //更新记录
            PlcAsrPushRecord updateRecord = new PlcAsrPushRecord();
            for(int i=0;i<list.size();i++){
                updateRecord = new PlcAsrPushRecord();
                updateRecord.setId(list.get(i).getId());
                updateRecord.setBatchNo(batchNo);
                updateRecord.setStatus(1);
                plcAsrPushRecordMapper.updateByPrimaryKeySelective(updateRecord);
            }
            //推送kafka
            Map<String,String> body = new HashMap<>();
            body.put("serialNo",batchNo);
            body.put("bucketName",bucketName);
            body.put("filePath",PATH+"/"+fileName);
            log.debug("asrPush:{}", JSON.toJSONString(body));
            String topic = configs.getAsrPushTopic().get("topic");
            String clusterName = configs.getAsrPushTopic().get("clusterName");
            Msg msg = Msg.builder().topic(topic).value(JSON.toJSONString(body).getBytes(Charsets.UTF_8)).build();
            producer.send(clusterName, msg, 10000);
            FileUtil.del(jsonFile);
        }catch (Exception e){
            log.warn("execute error:{}",externalData,e);
        }
    }

    public void checkMkdir(String path){
        File folder = new File(path);
        if (!folder.exists()) {
            try {
                folder.mkdirs();
            } catch (Exception e) {
                throw new CjjServerException(e);
            }
        }
    }
}