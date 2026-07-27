package cn.fintecher.fplms.service.listener.event;

import cn.caijiajia.callcenterssg.common.dto.ResultDto;
import cn.caijiajia.callcenterssg.feignclient.SsgFeignClient;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.entity.domain.PlcMultiCallStatus;
import cn.fintecher.fplms.entity.domain.PlcMultiCallTask;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.event.CaseStopPhoneEvent;
import cn.fintecher.fplms.service.repository.PlcMultiCallStatusRepository;
import cn.fintecher.fplms.service.repository.PlcMultiCallTaskRepository;
import cn.fintecher.fplms.service.service.enums.MultiCallTaskStatusEnum;
import cn.fintecher.fplms.service.utils.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.eventbus.AllowConcurrentEvents;
import com.google.common.eventbus.Subscribe;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Phone stop call listener.
 */
@Component
@Slf4j
public class PhoneStopCallListener extends AbstractEventBusListener{

    @Autowired
    private PlcMultiCallStatusRepository plcMultiCallStatusRepository;
    @Autowired
    private PlcMultiCallTaskRepository plcMultiCallTaskRepository;
    @Resource
    private Configs configs;
    @Resource
    private SsgFeignClient ssgFeignClient;

    @Value(value = "${ares.yixun.baseUrl}")
    private String baseUrl;

    /**
     * Execute.
     *
     * @param event the event
     */
    @Subscribe
    @AllowConcurrentEvents
    public void execute(CaseStopPhoneEvent event) {
        String action="号码";
        if(event.getConId()==null){
            action="案件";
        }
        log.info("{}停催-start，event:{}",action, JSONObject.toJSONString(event));
        //逻辑处理
        List<PlcMultiCallStatus> list = new ArrayList<>();
        if(event.getConId()==null){
            List<PlcMultiCallStatus> result = plcMultiCallStatusRepository.findByCaseNumber(event.getCaseNumber());
            if(CollectionUtils.isNotEmpty(result)){
                list.addAll(result);
            }
        }else{
            List<PlcMultiCallStatus> result = plcMultiCallStatusRepository.findByCaseNumberAndContId(event.getCaseNumber(),event.getConId());
            if(CollectionUtils.isNotEmpty(result)){
                list.addAll(result);
            }
        }
        // 根据话务商分组
        List<PlcMultiCallStatus> yixunList = Lists.newArrayList();
        List<PlcMultiCallStatus> heccList = Lists.newArrayList();
        if(CollectionUtils.isNotEmpty(list)){
            Map<String, List<PlcMultiCallStatus>> batchNumMap = list.stream().collect(Collectors.groupingBy(PlcMultiCallStatus::getBatchNum));
            for (Map.Entry<String, List<PlcMultiCallStatus>> batchNum : batchNumMap.entrySet()) {
                PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskRepository.findByBusinessNo(batchNum.getKey());
                if(CallServiceType.HECC.getCode().equals(plcMultiCallTask.getTelService())) {
                    heccList.addAll(batchNum.getValue());
                } else {
                    yixunList.addAll(batchNum.getValue());
                }
            }

        }
        yixunList.stream().forEach(item->{
            //请求亿迅
            try{
                if(StringUtils.isNotBlank(item.getCampaignId())){
                    String url = baseUrl+configs.getYixunStopUrl()+item.getCampaignId()+"/"+item.getContValue();
                    log.info("调用亿讯停呼任务请求地址：{}", url);
                    String response= HttpUtil.doGet(url);
                    log.info("调用亿讯停呼任务返回：{}", response);
                }
                item.setCodeStatus("4");
                item.setCallStatus("3");
                item.setUpdatedAt(new Date());
                plcMultiCallStatusRepository.save(item);
                PlcMultiCallStatus plcMultiCallStatusPending = plcMultiCallStatusRepository.findByBusinessNoPending(item.getBatchNum());
                if(plcMultiCallStatusPending==null){
                    PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskRepository.findByCampaignId(item.getCampaignId());
                    if(plcMultiCallTask!=null&& !StringUtils.equals(plcMultiCallTask.getStatus(), MultiCallTaskStatusEnum.FINISHED.name())){
                        plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FINISHED.name());
                        plcMultiCallTaskRepository.save(plcMultiCallTask);
                    }
                }
            }catch (Exception e){
                log.error("调用亿迅停呼任务异常：{}",e);
            }
        });

        heccList.forEach(item -> {
            //请求呼叫中心
            try{
                if(StringUtils.isNotBlank(item.getCampaignId())){
                    ResultDto<String> resultDto = ssgFeignClient.ssgStopCustomer(item.getCampaignId(),item.getContValue());
                    log.info("调用呼叫中心停呼任务返回：{}", JSONObject.toJSONString(resultDto));
                }
                // 更新当前任务状态为已停止
                item.setCodeStatus("4");
                item.setCallStatus("3");
                item.setUpdatedAt(new Date());
                plcMultiCallStatusRepository.save(item);
                // 检查同批次是否还有待处理的任务
                PlcMultiCallStatus plcMultiCallStatusPending = plcMultiCallStatusRepository.findByBusinessNoPending(item.getBatchNum());
                if(plcMultiCallStatusPending==null){
                    PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskRepository.findByCampaignId(item.getCampaignId());
                    // 如果没有待处理任务，且当前任务对应的呼叫任务不为空且未完成，则结束整个呼叫任务
                    if(plcMultiCallTask!=null&& !StringUtils.equals(plcMultiCallTask.getStatus(), MultiCallTaskStatusEnum.FINISHED.name())){
                        plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FINISHED.name());
                        plcMultiCallTaskRepository.save(plcMultiCallTask);
                        // 调用呼叫中心 ，停止任务， 触发结束逻辑
                        if(StringUtils.isNotBlank(plcMultiCallTask.getCampaignId())){
                            ResultDto<String> resultDto = ssgFeignClient.ssgDelete(plcMultiCallTask.getCampaignId());
                            log.info("调用呼叫中心结束任务返回：{}", JSON.toJSONString(resultDto));
                        }
                    }
                }
            }catch (Exception e){
                log.error("调用呼叫中心停呼任务异常：{}",e);
            }
        });



        log.info("{}停催-end，event:{}", action,JSONObject.toJSONString(event));
    }
}
