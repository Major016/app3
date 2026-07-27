package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCode;
import cn.caijiajia.aresjob.ares.domain.PlcUser;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.UserModel;

import java.util.LinkedList;
import java.util.List;

public interface CaseAllotAlgorithm {

    /**
     * @param ruleCode
     * @param caseInfoList
     * @param needAllotUsers 过滤后的经办
     */
    LinkedList<AllotRunningModel> execute(PlcRuleCode ruleCode, List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers);


    default void saveAllotCaseInfo(PlcRuleCode ruleCode, Long taskLogId, UserModel operator, List<PlcUser> allUsers, List<AllotRunningModel> allocatedUsers){
    };
}