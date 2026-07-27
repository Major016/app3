package cn.caijiajia.aresjob.repository;

import cn.caijiajia.aresjob.ares.domain.PlcHandle;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCode;
import cn.caijiajia.aresjob.ares.mapper.PlcHandleMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcRuleCodeExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcRuleCodeMapper;
import cn.caijiajia.aresjob.enums.CommonState;
import cn.caijiajia.aresjob.enums.RuleCategory;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class RuleCodeRepository {

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private PlcHandleMapper plcHandleMapper;

    @Resource
    private PlcRuleCodeMapper plcRuleCodeMapper;

    @Resource
    private PlcRuleCodeExtMapper plcRuleCodeExtMapper;

    public List<PlcRuleCode> getAllEnableRule(){
        Condition<PlcRuleCode> condition = new Condition<>(PlcRuleCode.class);
        condition.and()
                .andEqual(PlcRuleCode::getStatus, "ENABLED")
                .andNotEqual(PlcRuleCode::getRuleCategory, RuleCategory.OUTER);
        List<PlcRuleCode> ruleCodes = plcRuleCodeMapper.findAllByCondition(condition);

        return ruleCodes;
    }


    /**
     * 检查规则码是否存在
     * @param ruleCodeList
     * @return
     */
    public List<Long> checkIfRuleCodeExist(List<String> ruleCodeList) {
        Condition<PlcRuleCode> condition = new Condition<>(PlcRuleCode.class);
        condition.and().andIn(PlcRuleCode::getRuleCode, ruleCodeList).
                andEqual(PlcRuleCode::getStatus, CommonState.ENABLED.name()).
                andIn(PlcRuleCode::getRuleCategory, Lists.newArrayList(RuleCategory.AI.name(), RuleCategory.TEL.name(), RuleCategory.FORECAST.name()));

        List<PlcRuleCode> allByCondition = plcRuleCodeMapper.findAllByCondition(condition);
        List<Long> ruleCodeIdList = allByCondition.stream().map(item -> item.getId()).collect(Collectors.toList());
        return ruleCodeIdList;
    }

    public void clearUserRuleId(Long userId) {
        Condition<PlcHandle> condition = new Condition<>(PlcHandle.class);
        condition.and().andEqual(PlcHandle::getUserId, userId);

        plcHandleMapper.delete(condition);
    }

    /**
     * 新增规则码
     * @param userId 用户id
     * @param ruleCodeList 待插入的规则码
     * @param userModel 操作人信息
     */
    public void addRuleToUser(Long userId, List<Long> ruleCodeList, UserModel userModel) {
        /**
         * 查询用户已有的规则码
         */
        Condition<PlcHandle> condition = new Condition<>(PlcHandle.class);
        condition.and().andEqual(PlcHandle::getUserId, userId);

        List<PlcHandle> plcHandleList = plcHandleMapper.findAllByCondition(condition);

        Set<Long> existRuleSet;
        if(CollectionUtils.isEmpty(plcHandleList)){
            existRuleSet=new HashSet<>();
        }else {
             existRuleSet = plcHandleList.stream().map(PlcHandle::getRuleId).collect(Collectors.toSet());
        }

        List<PlcHandle> plcHandles = ruleCodeList.stream().filter(item->{
            if(existRuleSet.contains(item)){
                return false;
            }
            return true;
        }) .map(item -> {
            PlcHandle plcHandle = new PlcHandle();
            plcHandle.setUserId(userId);
            plcHandle.setRuleId(item);
            plcHandle.setCreatedRealName(userModel.getRealName());
            plcHandle.setCreatedId(userModel.getUserId());
            plcHandle.setUpdatedRealName(userModel.getRealName());
            plcHandle.setUpdatedId(userModel.getUserId());
            plcHandle.setCreatedAt(new Date());
            plcHandle.setUpdatedAt(new Date());
            return plcHandle;
        }).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(plcHandles)) {
            plcHandleMapper.saveAll(plcHandles);
        }
    }

    public List<Long> getEnableRuleIdByUserId(Long userId){
       return plcRuleCodeExtMapper.getEnableRuleIdByUserId(userId);
    }

    public List<String> getEnableRuleCodeByUserId(Long userId){
        return plcRuleCodeExtMapper.getEnableRuleCodeByUserId(userId);
    }

    public PlcRuleCode findByRuleCode(String ruleCode) {
        Condition<PlcRuleCode> condition = new Condition<>(PlcRuleCode.class);
        condition.and().andEqual(PlcRuleCode::getRuleCode, ruleCode).
                andEqual(PlcRuleCode::getStatus, CommonState.ENABLED.name());
        List<PlcRuleCode> plcRuleCodes = plcRuleCodeMapper.findAllByCondition(condition);
        if (!CollectionUtils.isEmpty(plcRuleCodes)) {
            return plcRuleCodes.get(0);
        }
        return null;
    }
}
