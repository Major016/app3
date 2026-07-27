package cn.caijiajia.aresplus.application.service.hecc;

import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcHeccAccountLogMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcHeccAccountMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcHeccAccount;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcHeccAccountLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 自研呼叫中心账户
 * 文件名：PlcHeccAccountService
 * 创建日期：2025/7/17
 * 作者：wangtianqi
 */
@Service
public class PlcHeccAccountService {


    @Resource
    private PlcHeccAccountLogMapper plcHeccAccountLogMapper;

    @Resource
    private PlcHeccAccountMapper plcHeccAccountMapper;


    /**
     * remove
     *
     * @param userId    userId
     * @param userModel userModel
     */
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long userId, UserModel userModel) {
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
            Condition<PlcHeccAccount> graphCondition = new Condition<>(PlcHeccAccount.class);
            graphCondition.and().andEqual(PlcHeccAccount::getAgentId, plcHeccAccountLog.getAgentId());
            PlcHeccAccount plcHeccAccount = new PlcHeccAccount();
            plcHeccAccount.setIsUse(2);
            plcHeccAccount.setUpdatedAt(new Date());
            plcHeccAccountMapper.update(plcHeccAccount, graphCondition);
        }
    }


}