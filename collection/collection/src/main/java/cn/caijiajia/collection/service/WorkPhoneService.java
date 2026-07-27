package cn.caijiajia.collection.service;

import cn.caijiajia.collection.ares.domain.PlcWorkPhoneSuspendRecord;
import cn.caijiajia.collection.ares.mapper.PlcWorkPhoneSuspendRecordMapper;
import cn.caijiajia.collectioncore.common.req.MsgInfoReq;
import cn.caijiajia.collectioncore.common.req.cycle.CallInfoReq;
import cn.caijiajia.collectioncore.common.resp.PcPhoneMsgResp;
import cn.caijiajia.collectioncore.common.resp.PcPhoneRecordingResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.feignclient.WorkPhoneFeignClient;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 工作电话服务类
 * 提供与工作电话相关的功能，例如查询、添加和更新工作电话。
 */
@Service
@Slf4j
public class WorkPhoneService {

    @Autowired
    private PlcWorkPhoneSuspendRecordMapper plcWorkPhoneSuspendRecordMapper;
    @Autowired
    private WorkPhoneFeignClient workPhoneFeignClient;
    /**
     * 获取工作电话的短信暂停状态。
     *
     * 本函数通过传入的电话号码，查询并返回该电话号码的短信暂停状态。
     * 状态可能包括但不限于：暂停中、未暂停、无法查询等。
     *
     * @param phone 电话号码，用于查询短信暂停状态。
     * @return 返回表示短信暂停状态的字符串。具体状态值的含义需要根据实现来确定。
     */
    public String getWorkPhoneSmsSuspendStatus(String phone) {
        //根据手机号查坐席信息Id
        Long userId = plcWorkPhoneSuspendRecordMapper.getUserIdByPhone(phone);
        if (userId == null) {
            return "0";
        }
        List<PlcWorkPhoneSuspendRecord> list =  plcWorkPhoneSuspendRecordMapper.getSuspendRecordByPhoneType(phone,userId,"SIM","SMS");
        if(CollectionUtils.isEmpty(list)){
            return "0";
        }
        //判断第一条是否超过了5分钟
        boolean isOverTime = DateUtil.between(DateUtil.date(),list.get(0).getSendTime(), DateUnit.MINUTE) > 5;
        if(!isOverTime){
            return "0";
        }
        List<String> dniss = list.stream().map(PlcWorkPhoneSuspendRecord::getDnis).collect(Collectors.toSet()).stream().collect(Collectors.toList());

        MsgInfoReq msgInfoReq = new MsgInfoReq();
        List<String> anis = new ArrayList<>();
        anis.add(phone);
        msgInfoReq.setAnis(anis);
        msgInfoReq.setDnis(dniss);
        ResultDto<List<PcPhoneMsgResp>> resultDto = workPhoneFeignClient.getPhoneMsgList(msgInfoReq);
        if(resultDto.getCode()!=200){
            return "D#888";
        }
        if(CollectionUtils.isEmpty(resultDto.getData())){
            return "1";
        }
        return resultDto.data.get(0).getSendOrReceiveDate()>list.get(0).getSendTime().getTime()? "0":"1";
    }

    /**
     * 获取工作电话的呼叫暂停状态。
     *
     * 本函数通过传入的电话号码，查询并返回该电话号码的呼叫暂停状态。
     * 呼叫暂停状态是一种电话服务设置，用于暂时阻止来电。
     *
     * @param phone 电话号码，用于查询呼叫暂停状态。
     * @return 返回字符串表示的呼叫暂停状态。具体状态值的含义需要根据实现来确定。
     */
    public String getWorkPhoneCallSuspendStatus(String phone) {
        //根据手机号查坐席信息Id
        Long userId = plcWorkPhoneSuspendRecordMapper.getUserIdByPhone(phone);
        if (userId == null) {
            return "0";
        }
        List<PlcWorkPhoneSuspendRecord> list =  plcWorkPhoneSuspendRecordMapper.getSuspendRecordByPhoneType(phone,userId,"SIM","CALL");
        if(CollectionUtils.isEmpty(list)){
            return "0";
        }
        //判断第一条是否超过了5分钟
        boolean isOverTime = DateUtil.between(DateUtil.date(),list.get(0).getSendTime(), DateUnit.MINUTE) > 5;
        if(!isOverTime){
            return "0";
        }
        List<String> dniss = list.stream().map(PlcWorkPhoneSuspendRecord::getDnis).collect(Collectors.toSet()).stream().collect(Collectors.toList());

        CallInfoReq callInfoReq = new CallInfoReq();
        List<String> anis = new ArrayList<>();
        anis.add(phone);
        callInfoReq.setAnis(anis);
        callInfoReq.setDnis(dniss);
        ResultDto<List<PcPhoneRecordingResp>> resultDto = workPhoneFeignClient.getCallList(callInfoReq);
        if(resultDto.getCode()!=200){
            return "D#888";
        }
        if(CollectionUtils.isEmpty(resultDto.getData())){
            return "1";
        }
        return resultDto.data.get(0).getCreateDate().getTime()>list.get(0).getSendTime().getTime()? "0":"1";
    }


    /**
     * 获取云手机的短信暂停状态。
     *
     * 本函数通过传入的电话号码，查询并返回该电话号码的短信暂停状态。
     * 状态可能包括但不限于：暂停中、未暂停、无法查询等。
     *
     * @param phone 电话号码，用于查询短信暂停状态。
     * @return 返回表示短信暂停状态的字符串。具体状态值的含义需要根据实现来确定。
     */
    public String getCloudMobileSmsSuspendStatus(String phone) {
        List<PlcWorkPhoneSuspendRecord> list =  plcWorkPhoneSuspendRecordMapper.getCloudSuspendRecordByPhoneType(phone,"SIM","SMS");
        if(CollectionUtils.isEmpty(list)){
            return "0";
        }
        //判断第一条是否超过了5分钟
        boolean isOverTime = DateUtil.between(DateUtil.date(),list.get(0).getSendTime(), DateUnit.MINUTE) > 5;
        if(!isOverTime){
            return "0";
        }
        List<String> dniss = list.stream().map(PlcWorkPhoneSuspendRecord::getDnis).collect(Collectors.toSet()).stream().collect(Collectors.toList());

        MsgInfoReq msgInfoReq = new MsgInfoReq();
        List<String> anis = new ArrayList<>();
        anis.add(phone);
        msgInfoReq.setAnis(anis);
        msgInfoReq.setDnis(dniss);
        ResultDto<List<PcPhoneMsgResp>> resultDto = workPhoneFeignClient.getPhoneMsgList(msgInfoReq);
        if(resultDto.getCode()!=200){
            return "D#888";
        }
        if(CollectionUtils.isEmpty(resultDto.getData())){
            return "1";
        }
        return resultDto.data.get(0).getSendOrReceiveDate()>list.get(0).getSendTime().getTime()? "0":"1";
    }



    /**
     * 获取云手机的呼叫暂停状态。
     *
     * 本函数通过传入的电话号码，查询并返回该电话号码的呼叫暂停状态。
     * 呼叫暂停状态是一种电话服务设置，用于暂时阻止来电。
     *
     * @param phone 电话号码，用于查询呼叫暂停状态。
     * @return 返回字符串表示的呼叫暂停状态。具体状态值的含义需要根据实现来确定。
     */
    public String getCloudMobileCallSuspendStatus(String phone) {
        List<PlcWorkPhoneSuspendRecord> list =  plcWorkPhoneSuspendRecordMapper.getCloudSuspendRecordByPhoneType(phone,"SIM","CALL");
        if(CollectionUtils.isEmpty(list)){
            return "0";
        }
        //判断第一条是否超过了5分钟
        boolean isOverTime = DateUtil.between(DateUtil.date(),list.get(0).getSendTime(), DateUnit.MINUTE) > 5;
        if(!isOverTime){
            return "0";
        }
        List<String> dniss = list.stream().map(PlcWorkPhoneSuspendRecord::getDnis).collect(Collectors.toSet()).stream().collect(Collectors.toList());

        CallInfoReq callInfoReq = new CallInfoReq();
        List<String> anis = new ArrayList<>();
        anis.add(phone);
        callInfoReq.setAnis(anis);
        callInfoReq.setDnis(dniss);
        ResultDto<List<PcPhoneRecordingResp>> resultDto = workPhoneFeignClient.getCallList(callInfoReq);
        if(resultDto.getCode()!=200){
            return "D#888";
        }
        if(CollectionUtils.isEmpty(resultDto.getData())){
            return "1";
        }
        return resultDto.data.get(0).getCreateDate().getTime()>list.get(0).getSendTime().getTime()? "0":"1";
    }

}
