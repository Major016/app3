package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.common.constant.CallErrorCodeEnum;
import cn.caijiajia.collectionengine.common.constant.Constants;
import cn.caijiajia.collectionengine.common.constant.DistributeLockConstant;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.ares.*;
import cn.caijiajia.collectionengine.enums.EmptyExecStatus;
import cn.caijiajia.collectionengine.mapper.ares.*;
import cn.caijiajia.collectionengine.req.UpdateRingingResultReq;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 话务服务类
 * @author qiumingli3368
 * @date 2025/2/8 16:01
 */
@Service
@Slf4j
public class CallRecordService {

    @Resource
    private PlcCallRecordExtMapper plcCallRecordExtMapper;

    @Resource
    private PlcCallRecordUpdateLogMapper plcCallRecordUpdateLogMapper;

    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;

    @Resource
    private Configs configs;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private PhoneEventService phoneEventService;
    /**
     * 话务振铃结果更新
     * @param req req
     * @return String
     */
    public String updateRingingResult(UpdateRingingResultReq req) {
        log.info("话务振铃结果更新 start： req：{}", JSONObject.toJSONString(req));

        //传入的数据
        String ringResult = req.getNewRingResult();
        String bizSerial = req.getBizSerial();
        String taskId = req.getTaskId();
        String actionSerial = req.getActionSerial();
        String callId = req.getCallId();
        String telService = req.getTelService();

        // 校验参数
        if (StringUtils.isAnyEmpty(callId, ringResult, bizSerial, taskId, actionSerial, telService)) {
            log.info("话务振铃结果更新 param is null： req：{}", JSONObject.toJSONString(req));
            //先构建PlcCallRecordUpdateLog
            PlcCallRecordUpdateLog plcCallRecordUpdateLog = new PlcCallRecordUpdateLog();
            plcCallRecordUpdateLog.setBizSerial(bizSerial);
            plcCallRecordUpdateLog.setCallId(callId);
            plcCallRecordUpdateLog.setTaskId(taskId);
            plcCallRecordUpdateLog.setActionSerial(actionSerial);
            plcCallRecordUpdateLog.setTelService(telService);
            try {
                int parseInt = Integer.parseInt(ringResult);
                plcCallRecordUpdateLog.setNewRingResult(parseInt);
            } catch (Exception e) {
                //什么都不做
                log.warn("话务振铃结果更新 param is null，and ringResult parseInt error： ringResult：{}", ringResult);
            }
            plcCallRecordUpdateLog.setStatus(EmptyExecStatus.FAIL.name());
            plcCallRecordUpdateLog.setErrorCode(CallErrorCodeEnum.PARAM_ERROR.name());
            plcCallRecordUpdateLog.setErrorMsg(CallErrorCodeEnum.PARAM_ERROR.getDesc());
            plcCallRecordUpdateLogMapper.insertSelective(plcCallRecordUpdateLog);
            return plcCallRecordUpdateLog.getErrorMsg();
        }

        //加锁
        String key = DistributeLockConstant.UPDATE_RINGING_RESULT_LOCK + callId;
        boolean isLock = distributedLock.tryLock(key);

        if (!isLock) {
            log.info("话务振铃结果更新 lock is fail： req：{}", JSONObject.toJSONString(req));
            return "该callId已经再更新中，不能重复调用";
        }

        PlcCallRecordUpdateLog plcCallRecordUpdateLog = new PlcCallRecordUpdateLog();
        try {
            log.info("话务振铃结果更新 lock is success： req：{}", JSONObject.toJSONString(req));
            // 获取配置，获取话务记录存在的天数
            Integer callRecordExistDate = configs.getCallRecordExistDate();
            String timeAtAddAay = DateUtils.convert2Str(DateUtils.getTimeAtAddAay(DateUtils.currentDay(), -callRecordExistDate + 1), DateUtils.YMDHMS2);
            log.info("timeAtAddAay:{}", timeAtAddAay);
            List<Integer> callResultCodeTable = configs.getCallResultCodeTable();
            //先构建PlcCallRecordUpdateLog
            plcCallRecordUpdateLog.setBizSerial(bizSerial);
            plcCallRecordUpdateLog.setCallId(callId);
            plcCallRecordUpdateLog.setTaskId(taskId);
            plcCallRecordUpdateLog.setActionSerial(actionSerial);
            plcCallRecordUpdateLog.setTelService(telService);

            boolean fail = false;
            try {
                int parseInt = Integer.parseInt(ringResult);
                plcCallRecordUpdateLog.setNewRingResult(parseInt);
            } catch (Exception ex) {
                log.warn("话务振铃结果更新 ring_result不是数字： ringResult：{}", ringResult);
                //说明转换不了，则ring_result不是数字
                plcCallRecordUpdateLog.setErrorCode(CallErrorCodeEnum.RING_RESULT_NOT_NUMBER.name());
                plcCallRecordUpdateLog.setErrorMsg(CallErrorCodeEnum.RING_RESULT_NOT_NUMBER.getDesc());
                plcCallRecordUpdateLog.setStatus(EmptyExecStatus.FAIL.name());
                fail = true;
            }
            Map<String, List<String>> telServiceList = configs.getTelServiceCallUuid();
            List<String> allTel = telServiceList.get(Constants.ALL);
            if (CollectionUtils.isEmpty(allTel) || !allTel.contains(telService)) {
                plcCallRecordUpdateLog.setErrorCode(CallErrorCodeEnum.NOT_EXIST_ENUM_TEL_SERVICE.name());
                plcCallRecordUpdateLog.setErrorMsg(CallErrorCodeEnum.NOT_EXIST_ENUM_TEL_SERVICE.getDesc());
                plcCallRecordUpdateLog.setStatus(EmptyExecStatus.FAIL.name());
                fail = true;
            }

            if(!fail){
                List<String> serviceCallUuid = telServiceList.get(Constants.CALL_UUID);
                PlcCallRecord plcCallRecord;
                //如果是aochuang，callId变成calluuid
                if(serviceCallUuid.contains(telService)){
                    plcCallRecord = plcCallRecordMapper.selectByCalluuidAndTime(callId, timeAtAddAay);
                    if(Objects.nonNull(plcCallRecord)){
                        callId = plcCallRecord.getCallId();
                    }
                } else {
                    plcCallRecord = plcCallRecordMapper.selectByCallIdAndTime(callId, timeAtAddAay);
                }

                //call_id必须plc_call_record表中存在且是90天之内的数据
                if(Objects.isNull(plcCallRecord)){
                    plcCallRecordUpdateLog.setErrorCode(CallErrorCodeEnum.RING_RESULT_NOT_EXIST.name());
                    plcCallRecordUpdateLog.setErrorMsg(CallErrorCodeEnum.RING_RESULT_NOT_EXIST.getDesc());
                    plcCallRecordUpdateLog.setStatus(EmptyExecStatus.FAIL.name());
                } else {
                    Integer oldRingRes = plcCallRecord.getRingingResult();
                    if(oldRingRes != 0){
                        //对应call_record数据的ring_result数据必须是0才可修改
                        plcCallRecordUpdateLog.setErrorCode(CallErrorCodeEnum.RING_RESULT_NOT_ZERO.name());
                        plcCallRecordUpdateLog.setErrorMsg(CallErrorCodeEnum.RING_RESULT_NOT_ZERO.getDesc());
                        plcCallRecordUpdateLog.setStatus(EmptyExecStatus.FAIL.name());
                    } else if(!callResultCodeTable.contains(plcCallRecordUpdateLog.getNewRingResult())){
                        //ring_result必须是数字并且必须在对应的code码表内
                        plcCallRecordUpdateLog.setErrorCode(CallErrorCodeEnum.NOT_EXIST_CODE_TABLE.name());
                        plcCallRecordUpdateLog.setErrorMsg(CallErrorCodeEnum.NOT_EXIST_CODE_TABLE.getDesc());
                        plcCallRecordUpdateLog.setStatus(EmptyExecStatus.FAIL.name());
                    } else {
                        //修改call_id对应的call_record_ext的original_ring_result，original_ring_result必须是-1才可修改;
                        PlcCallRecordExt plcCallRecordExt = plcCallRecordExtMapper.selectByCallId(callId);
                        if(Objects.isNull(plcCallRecordExt)){
                            plcCallRecordUpdateLog.setErrorCode(CallErrorCodeEnum.CALL_RECORD_EXT_NOT_EXIST.name());
                            plcCallRecordUpdateLog.setErrorMsg(CallErrorCodeEnum.CALL_RECORD_EXT_NOT_EXIST.getDesc());
                            plcCallRecordUpdateLog.setStatus(EmptyExecStatus.FAIL.name());
                        } else {
                            //进行更新，并且限定ring_result为0
                            int callRes = plcCallRecordMapper.updateByIdForRingingResult(plcCallRecord.getId(), plcCallRecordUpdateLog.getNewRingResult());
                            if(callRes == 1){
                                //说明更新成功，再更新ext表 并且ring_result为-1
                                int callExtRes = plcCallRecordExtMapper.updateByIdForRingingResult(plcCallRecordExt.getId(), oldRingRes);
                                if(callExtRes != 1){
                                    //更新ext表失败，记录日志
                                    log.warn(" plcCallRecordExt更新失败，callId：{}", callId);
                                    plcCallRecordUpdateLog.setStatus(EmptyExecStatus.SUCCESS.name());
                                } else {
                                    plcCallRecordUpdateLog.setStatus(EmptyExecStatus.SUCCESS.name());
                                }
                                //保存事件
                                phoneEventService.savePhoneEvent(plcCallRecord);
                            } else {
                                log.warn(" plcCallRecord更新失败，callId：{}", callId);
                                plcCallRecordUpdateLog.setErrorCode(CallErrorCodeEnum.PLC_CALL_RECORD_UPDATE_FAIL.name());
                                plcCallRecordUpdateLog.setErrorMsg(CallErrorCodeEnum.PLC_CALL_RECORD_UPDATE_FAIL.getDesc());
                                plcCallRecordUpdateLog.setStatus(EmptyExecStatus.FAIL.name());
                            }
                        }
                    }
                }
            }
            //新增一条话务更正记录
            plcCallRecordUpdateLogMapper.insertSelective(plcCallRecordUpdateLog);
        } catch (Exception e) {
            log.warn("话务振铃结果更新失败", e);
        } finally {
            distributedLock.unlock(key);
        }
        return plcCallRecordUpdateLog.getErrorMsg();
    }
}
