package cn.caijiajia.aresjob.job.context;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCode;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedList;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DistributeContext {

    private PlcRuleCode ruleCode;

    private List<PlcCaseInfo> caseInfoList;

    private LinkedList<AllotRunningModel> needAllotUsers;

}
