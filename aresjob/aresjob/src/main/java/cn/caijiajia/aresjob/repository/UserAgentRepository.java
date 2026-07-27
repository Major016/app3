package cn.caijiajia.aresjob.repository;


import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.enums.CallServiceType;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.aresjob.enums.ProfessionalStatus;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Repository
public class UserAgentRepository {

    @Resource
    private PlcUserAgentRecordMapper plcUserAgentRecordMapper;

    @Resource
    public PlcAgentResourcePoolMapper plcAgentResourcePoolMapper;

    @Resource
    public PlcHeccAccountMapper plcHeccAccountMapper;

    @Resource
    private PlcHeccAccountLogMapper plcHeccAccountLogMapper;

    @Resource
    public UserRepository userRepository;
    @Resource
    public PlcUserAgentRecordRepository plcUserAgentRecordRepository;

    @Autowired
    private PlcUserAgentInfoMapper plcUserAgentInfoMapper;

    @Autowired
    private PlcAgentServiceMapper plcAgentServiceMapper;

    /**
     * 释放亿讯、度言
     *
     * @param userId userId
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void deleteAllAgentRecord(Long userId){
        Condition<PlcUserAgentRecord> graphCondition = new Condition<>(PlcUserAgentRecord.class);
        graphCondition.and().andEqual(PlcUserAgentRecord::getUserId, userId).
                andEqual(PlcUserAgentRecord::getDeleteStatus, "0");
        List<PlcUserAgentRecord> allByCondition = plcUserAgentRecordMapper.findAllByCondition(graphCondition);
        if (!CollectionUtils.isEmpty(allByCondition)) {
            PlcUserAgentRecord plcUserAgentRecord = allByCondition.get(0);
            plcUserAgentRecord.setDeleteStatus("1");
            plcUserAgentRecord.setUpdatedAt(new Date());
            plcUserAgentRecord.setUpdatedId(Constants.SYSTEM_ID);
            plcUserAgentRecord.setUpdatedRealName(Constants.SYSTEM_STR);
            plcUserAgentRecordMapper.updateByPrimaryKey(plcUserAgentRecord);
            //回收坐席资源
            setAgentAvailable(plcUserAgentRecord.getAgentId());
        }
        Condition<PlcHeccAccountLog> heccAccountLogCondition = new Condition<>(PlcHeccAccountLog.class);
        heccAccountLogCondition.and().andEqual(PlcHeccAccountLog::getUserId, userId).
                andEqual(PlcHeccAccountLog::getDeleteStatus, "0");
        List<PlcHeccAccountLog> allHeccByCondition = plcHeccAccountLogMapper.findAllByCondition(heccAccountLogCondition);
        if (!CollectionUtils.isEmpty(allHeccByCondition)) {
            PlcHeccAccountLog plcHeccAccountLog = allHeccByCondition.get(0);
            plcHeccAccountLog.setDeleteStatus("1");
            plcHeccAccountLog.setUpdatedAt(new Date());
            plcHeccAccountLog.setUpdatedId(Constants.SYSTEM_ID);
            plcHeccAccountLog.setUpdatedRealName(Constants.SYSTEM_STR);
            plcHeccAccountLogMapper.updateByPrimaryKey(plcHeccAccountLog);
            //回收坐席资源
            setHeccAgentAvailable(plcHeccAccountLog.getAgentId());
        }
        deleteDuYan(userId);
    }

    private void deleteDuYan(Long userId) {
        PlcUserAgentInfo userAgentInfo = plcUserAgentInfoMapper.findByDeleteStatusAndUserId(0, userId);
        if (Objects.nonNull(userAgentInfo)) {
            Date date = new Date();
            String accountId = userAgentInfo.getAccountId();
            PlcAgentService agentService = plcAgentServiceMapper.findByAccountId(accountId);
            agentService.setIsUse(0);
            agentService.setUpdatedAt(date);
            userAgentInfo.setDeleteStatus(1);
            userAgentInfo.setUpdatedAt(date);
            userAgentInfo.setUpdatedId(Constants.SYSTEM_ID);
            userAgentInfo.setUpdatedRealName(Constants.SYSTEM_STR);
            plcUserAgentInfoMapper.updateByPrimaryKey(userAgentInfo);
            plcAgentServiceMapper.updateByPrimaryKey(agentService);
        }
    }

    public void setAgentAvailable(String agentId){
        Condition<PlcAgentResourcePool> graphCondition = new Condition<>(PlcAgentResourcePool.class);
        graphCondition.and().andEqual(PlcAgentResourcePool::getAgentId, agentId);
        PlcAgentResourcePool plcAgentResourcePool = new PlcAgentResourcePool();
        plcAgentResourcePool.setIsUse(0);
        plcAgentResourcePool.setUpdatedAt(new Date());
        plcAgentResourcePoolMapper.update(plcAgentResourcePool, graphCondition);
    }

    public void setHeccAgentAvailable(String agentId){
        Condition<PlcHeccAccount> graphCondition = new Condition<>(PlcHeccAccount.class);
        graphCondition.and().andEqual(PlcHeccAccount::getAgentId, agentId);
        PlcHeccAccount plcHeccAccount = new PlcHeccAccount();
        plcHeccAccount.setIsUse(2);
        plcHeccAccount.setUpdatedAt(new Date());
        plcHeccAccountMapper.update(plcHeccAccount, graphCondition);
    }


    public void insertAgentRecord(Long userId, UserModel userModel) {
        PlcUserAgentRecord userAgentRecord = plcUserAgentRecordRepository.findByUserIdAndDeleteStatus(userId, "0");
        if (Objects.nonNull(userAgentRecord)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_AGENT_EXISTS_ERROR_CODE, ErrorResponseConstant.PERSON_EXEC_AGENT_EXISTS_ERROR_MSG);
        }
        /**
         * 检查是否完成
         */
        Condition<PlcAgentResourcePool> graphCondition = new Condition<>(PlcAgentResourcePool.class);
        graphCondition.and().andEqual(PlcAgentResourcePool::getIsUse, 0);
        long count = plcAgentResourcePoolMapper.countByCondition(graphCondition);

        if(count == 0){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_AGENT_NUM_NULL_CODE, ErrorResponseConstant.PERSON_EXEC_AGENT_NUM_NULL_MSG);
        }

        List<PlcAgentResourcePool> agentResourcePools = plcAgentResourcePoolMapper.findAllByConditionHints(graphCondition, new Hints()
                .addSort("id", Direction.DESC).limit(1));

        if(agentResourcePools.size() == 0){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_AGENT_NUM_NULL_CODE, ErrorResponseConstant.PERSON_EXEC_AGENT_NUM_NULL_MSG);
        }

        PlcUser user = userRepository.findUserInfoByUserId(userId);
        if (Objects.isNull(user) || !StringUtils.equals(user.getUserStatus(), ProfessionalStatus.ONTHEJOB.name())) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_USER_NULL_CODE, ErrorResponseConstant.PERSON_EXEC_USER_NULL_MSG);
        }

        /**
         * 在 plcAgentResourcePool 表中插入记录
         */
        PlcAgentResourcePool plcAgentResourcePool = agentResourcePools.get(0);
        String agentId = plcAgentResourcePool.getAgentId();
        PlcUserAgentRecord plcUserAgentRecord = new PlcUserAgentRecord();
        plcUserAgentRecord.setUserId(userId);
        plcUserAgentRecord.setEmployeeNumber(user.getEmployeeNumber());
        plcUserAgentRecord.setDeptId(user.getDeptId());
        plcUserAgentRecord.setAgentId(agentId);
        plcUserAgentRecord.setAgentExt(plcAgentResourcePool.getAgentExt());
        plcUserAgentRecord.setTelService("亿讯");
        plcUserAgentRecord.setDeleteStatus("0");
        plcUserAgentRecord.setCperatorId(userModel.getUserId());
        plcUserAgentRecord.setCreatedRealName(userModel.getRealName());
        plcUserAgentRecord.setUpdatedId(userModel.getUserId());
        plcUserAgentRecord.setUpdatedRealName(userModel.getRealName());
        plcUserAgentRecord.setCreatedAt(new Date());
        plcUserAgentRecord.setUpdatedAt(new Date());
        plcUserAgentRecordMapper.save(plcUserAgentRecord);

        /**
         * 设置坐席号为已用
         */
        Condition<PlcAgentResourcePool> agentIdCondition = new Condition<>(PlcAgentResourcePool.class);
        agentIdCondition.and().andEqual(PlcAgentResourcePool::getAgentId, agentId);
        PlcAgentResourcePool plcAgentResourcePool1 = new PlcAgentResourcePool();
        plcAgentResourcePool1.setIsUse(1);
        plcAgentResourcePool1.setUpdatedAt(new Date());

        plcAgentResourcePoolMapper.update(plcAgentResourcePool1, agentIdCondition);

    }


    /**
     * 单个分配呼叫中心话务账号
     *
     * @param userId                     用户
     * @param userModel                      当前操作用户
     * @return String 结果
     */
    public void insertHeccAgentRecord(Long userId, UserModel userModel) {
        Condition<PlcHeccAccountLog> heccAccountLogCondition = new Condition<>(PlcHeccAccountLog.class);
        heccAccountLogCondition.and().andEqual(PlcHeccAccountLog::getUserId, userId).
                andEqual(PlcHeccAccountLog::getDeleteStatus, "0");
        PlcHeccAccountLog userHeccByCondition = plcHeccAccountLogMapper.findOne(heccAccountLogCondition);
        if (Objects.nonNull(userHeccByCondition)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_AGENT_EXISTS_ERROR_CODE, ErrorResponseConstant.PERSON_EXEC_AGENT_EXISTS_ERROR_MSG);
        }
        /**
         * 检查是否完成
         */
        Condition<PlcHeccAccount> graphCondition = new Condition<>(PlcHeccAccount.class);
        graphCondition.and().andEqual(PlcHeccAccount::getIsUse, 0);
        long count = plcHeccAccountMapper.countByCondition(graphCondition);

        if(count == 0){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_AGENT_NUM_NULL_CODE, ErrorResponseConstant.PERSON_EXEC_AGENT_NUM_NULL_MSG);
        }

        List<PlcHeccAccount> agentResourcePools = plcHeccAccountMapper.findAllByConditionHints(graphCondition, new Hints()
                .addSort("id", Direction.ASC).limit(1));

        if(agentResourcePools.size() == 0){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_AGENT_NUM_NULL_CODE, ErrorResponseConstant.PERSON_EXEC_AGENT_NUM_NULL_MSG);
        }

        PlcUser user = userRepository.findUserInfoByUserId(userId);
        if (Objects.isNull(user) || !StringUtils.equals(user.getUserStatus(), ProfessionalStatus.ONTHEJOB.name())) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_USER_NULL_CODE, ErrorResponseConstant.PERSON_EXEC_USER_NULL_MSG);
        }

        PlcHeccAccount plcHeccAccount = agentResourcePools.get(0);
        String agentId = plcHeccAccount.getAgentId();
        PlcHeccAccountLog plcHeccAccountLog = new PlcHeccAccountLog();
        plcHeccAccountLog.setUserId(userId);
        plcHeccAccountLog.setEmployeeNumber(user.getEmployeeNumber());
        plcHeccAccountLog.setDeptId(user.getDeptId());
        plcHeccAccountLog.setAgentId(agentId);
        plcHeccAccountLog.setAgentExt(plcHeccAccount.getAgentExt());
        plcHeccAccountLog.setTelService(plcHeccAccount.getTelService());
        plcHeccAccountLog.setDeleteStatus("0");
        plcHeccAccountLog.setCperatorId(userModel.getUserId());
        plcHeccAccountLog.setCreatedRealName(userModel.getRealName());
        plcHeccAccountLog.setUpdatedId(userModel.getUserId());
        plcHeccAccountLog.setUpdatedRealName(userModel.getRealName());
        plcHeccAccountLog.setCreatedAt(new Date());
        plcHeccAccountLog.setUpdatedAt(new Date());
        plcHeccAccountLogMapper.save(plcHeccAccountLog);

        /**
         * 设置坐席号为已用
         */
        Condition<PlcHeccAccount> agentIdCondition = new Condition<>(PlcHeccAccount.class);
        agentIdCondition.and().andEqual(PlcHeccAccount::getAgentId, agentId);
        PlcHeccAccount plcHeccAccount1 = new PlcHeccAccount();
        plcHeccAccount1.setIsUse(1);
        plcHeccAccount1.setUpdatedAt(new Date());

        plcHeccAccountMapper.update(plcHeccAccount1, agentIdCondition);
    }



}

