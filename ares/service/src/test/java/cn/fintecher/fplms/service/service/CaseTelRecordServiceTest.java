//package cn.fintecher.fplms.service.service;
//
//import cn.fintecher.fplms.common.enums.CallType;
//import cn.fintecher.fplms.common.enums.CustType;
//import cn.fintecher.fplms.common.enums.PhoneStatus;
//import cn.fintecher.fplms.common.enums.Relationship;
//import cn.fintecher.fplms.common.model.UserModel;
//import cn.fintecher.fplms.entity.domain.CaseTelRecord;
//import cn.fintecher.fplms.service.model.request.CaseTelRecordAddRequest;
//import cn.fintecher.fplms.service.repository.CaseTelRecordRepository;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.MockitoJUnitRunner;
//
//import java.math.BigDecimal;
//import java.util.Calendar;
//import java.util.GregorianCalendar;
//
//import static org.mockito.Mockito.verify;
//
//@RunWith(MockitoJUnitRunner.class)
//public class CaseTelRecordServiceTest {
//
//    @Mock
//    private CaseTelRecordRepository mockCaseTelRecordRepository;
//
//    @InjectMocks
//    private CaseTelRecordService caseTelRecordServiceUnderTest;
//
//    @Test
//    public void testSaveSummary() {
//        // Setup
//        final CaseTelRecordAddRequest request = new CaseTelRecordAddRequest();
//        request.setCaseId(0L);
//        request.setRelationship(Relationship.SELF);
//        request.setTargetName("personalName");
//        request.setTargetPhone("targetPhone");
//        request.setPhoneStatus(PhoneStatus.NORMAL);
//        request.setPromiseAmt(new BigDecimal("0.00"));
//        request.setFollowContent("followContent");
//        request.setCallType(CallType.CALLER);
//        request.setCustType(CustType.MAIN);
//        request.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//
//        final UserModel userModel = UserModel.builder()
//                .realName("realName")
//                .userId(0L)
//                .companyCode("companyCode")
//                .build();
//
//        // Run the test
//        caseTelRecordServiceUnderTest.saveSummary(request, userModel);
//
//
//    }
//}
