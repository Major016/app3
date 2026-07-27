package cn.fintecher.fplms.service.utils;

import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import cn.fintecher.fplms.common.enums.DistributionMode;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.model.request.ManualAllotCaseRequest;
import cn.fintecher.fplms.service.model.request.OutSourceCasePoolRequest;
import cn.fintecher.fplms.service.model.request.TelAllCasePoolRequestBaseBase;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;


/**
 * @author
 */
@RunWith(MockitoJUnitRunner.class)
public class AllotCaseReqConvertTest {

    @Test
    public void testToManualAllotRequest() throws Exception {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setDistributionMode(DistributionMode.NEW_AVERAGE);
        request.setTurnProperty(TurnProperty.ASSIST);
        request.setRuleId(0L);
        request.setCaseNumbers(new ArrayList<>());
        request.setHandleResponses(new HashSet<>());
        request.setIsFullData(false);
        request.setTelAllCasePoolRequestBaseBase(new TelAllCasePoolRequestBaseBase());
        request.setOutSourceCasePoolRequest(new OutSourceCasePoolRequest());
        request.setExcelFlag(0);
        request.setAssistDays(0);
        request.setRuleCode(new RuleCode());
        request.setFileId("");
        request.setCaseSum(0);
        request.setOverdueAmountSum(new BigDecimal("0"));
        request.setErrorMsg("");
        request.setRuleCategory(RuleCategory.SELF);
        request.setAmountType("");
        ManualAllotRequest result = AllotCaseReqConvert.toManualAllotRequest(request, Arrays.<CaseInfo>asList(new CaseInfo()), Arrays.<HandleResponse>asList(new HandleResponse()));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme