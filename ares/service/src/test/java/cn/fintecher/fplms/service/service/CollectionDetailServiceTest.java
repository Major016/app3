package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.entity.domain.CollectionDetail;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.CollectionDetailRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CollectionDetailServiceTest {

    @Mock
    private CollectionDetailRepository mockCollectionDetailRepository;

    @InjectMocks
    private CollectionDetailService collectionDetailServiceUnderTest;

    @Test
    public void testSaveCollectionDetail() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setRealName("realName");
        user.setCaseSwitch(SwitchState.OPEN);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> userList = Arrays.asList(user);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);

        // Run the test
        collectionDetailServiceUnderTest.saveCollectionDetail(userList, 0L, ruleCode);


    }
}
