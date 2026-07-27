package cn.fintecher.fplms.service.service.casedistribute;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.domain.TaskLog;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.AllotRunningModel;

import java.util.LinkedList;
import java.util.List;

public interface CaseAllotAlgorithm {

    /**
     * @param ruleCode
     * @param caseInfoList
     * @param needAllotUsers 过滤后的经办
     */
    LinkedList<AllotRunningModel> execute(RuleCode ruleCode, List<CaseInfo> caseInfoList, List<User> needAllotUsers);
}
