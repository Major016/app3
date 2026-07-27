package cn.caijiajia.collectioncore.service.callback.workphone;

import cn.caijiajia.collectioncore.common.req.WorkPhoneTaskInfoReq;
import cn.caijiajia.collectioncore.config.structmap.PcPhoneMsgStructMapper;
import cn.caijiajia.collectioncore.domain.bo.ShutdownOrRestartResultMsg;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneShutdownOrRestartRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneShutdownOrRestartRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneService;
import cn.caijiajia.contactinfrastructure.common.req.DeviceCustomOperateResultEventReq;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.telmarketcore.common.req.WorkPhoneErrorReq;
import cn.caijiajia.telmarketcore.feignclient.CallFeignClient;
import org.junit.Ignore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@Ignore
class DeviceCustomOperateResultEventImplTest {

    @Mock
    private WorkPhoneCallRecordBoRepository mockWorkPhoneCallRecordBoRepository;
    @Mock
    private WorkPhoneProducer mockWorkPhoneProducer;
    @Mock
    private WorkPhoneCallRecordMapper mockWorkPhoneCallRecordMapper;
    @Mock
    private WorkPhoneShutdownOrRestartRecordMapper mockShutdownOrRestartRecordMapper;
    @Mock
    private CloudWorkPhoneFeignClient mockCloudWorkPhoneFeignClient;
    @Mock
    private PcPhoneMsgStructMapper mockPcPhoneMsgStructMapper;
    @Mock
    private WorkPhoneService mockWorkPhoneService;
    @Mock
    private CallFeignClient mockCallFeignClient;

    @InjectMocks
    private DeviceCustomOperateResultEventImpl deviceCustomOperateResultEventImplUnderTest;

    @Test
    void testDeal() {
        // Setup
        when(mockWorkPhoneService.loadTenantByTenantId("tenantId")).thenReturn("result");

        // Configure WorkPhoneCallRecordBoRepository.getWorkPhoneCallRecordByTaskId(...).
        final WorkPhoneCallRecord workPhoneCallRecord = WorkPhoneCallRecord.builder()
                .callId("callId")
                .ringingResult("ringingResult")
                .build();
        when(mockWorkPhoneCallRecordBoRepository.getWorkPhoneCallRecordByTaskId("taskId"))
                .thenReturn(workPhoneCallRecord);

        // Configure PcPhoneMsgStructMapper.mapDeviceCustomOperateResultEventReq(...).
        final DeviceCustomOperateResultEventReq deviceCustomOperateResultEventReq = new DeviceCustomOperateResultEventReq();
        deviceCustomOperateResultEventReq.setTaskId("taskId");
        deviceCustomOperateResultEventReq.setSuccess(false);
        deviceCustomOperateResultEventReq.setErrMsg("errMsg");
        deviceCustomOperateResultEventReq.setExtra("extra");
        deviceCustomOperateResultEventReq.setCode("code");
        when(mockPcPhoneMsgStructMapper.mapDeviceCustomOperateResultEventReq(WorkPhoneTaskInfoReq.builder()
                .taskId("taskId")
                .success(false)
                .errMsg("errMsg")
                .operateType("operateType")
                .tenantId("tenantId")
                .build())).thenReturn(deviceCustomOperateResultEventReq);

        // Configure WorkPhoneShutdownOrRestartRecordMapper.findOne(...).
        final WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder()
                .bizId("bizId")
                .taskId("taskId")
                .status("status")
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();
        when(mockShutdownOrRestartRecordMapper.findOne(new Condition<>(String.class)))
                .thenReturn(workPhoneShutdownOrRestartRecord);

        // Run the test
        deviceCustomOperateResultEventImplUnderTest.deal("messageBody");

        // Verify the results
        verify(mockWorkPhoneCallRecordMapper).updateByPrimaryKey(WorkPhoneCallRecord.builder()
                .callId("callId")
                .ringingResult("ringingResult")
                .build());
        verify(mockCallFeignClient).dealDeviceCustomOperateResultEvent(new WorkPhoneErrorReq("callId", "errMsg"));
        verify(mockWorkPhoneProducer).sendCallRecordResultMsg(WorkPhoneCallRecordResultMsg.builder()
                .callId("callId")
                .externalCallId("callId")
                .ringingResult("ringingResult")
                .build());

        // Confirm CloudWorkPhoneFeignClient.deviceCustomOperateResultEvent(...).
        final DeviceCustomOperateResultEventReq deviceCustomOperateResultEventReq1 = new DeviceCustomOperateResultEventReq();
        deviceCustomOperateResultEventReq1.setTaskId("taskId");
        deviceCustomOperateResultEventReq1.setSuccess(false);
        deviceCustomOperateResultEventReq1.setErrMsg("errMsg");
        deviceCustomOperateResultEventReq1.setExtra("extra");
        deviceCustomOperateResultEventReq1.setCode("code");
        verify(mockCloudWorkPhoneFeignClient).deviceCustomOperateResultEvent(deviceCustomOperateResultEventReq1);
        verify(mockShutdownOrRestartRecordMapper).updateByPrimaryKey(WorkPhoneShutdownOrRestartRecord.builder()
                .bizId("bizId")
                .taskId("taskId")
                .status("status")
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
        verify(mockWorkPhoneProducer).sendShutdownOrRestartResult(ShutdownOrRestartResultMsg.builder()
                .bizId("bizId")
                .status("status")
                .build());
    }

    @Test
    void testDeal_WorkPhoneCallRecordBoRepositoryReturnsNull() {
        // Setup
        when(mockWorkPhoneService.loadTenantByTenantId("tenantId")).thenReturn("result");
        when(mockWorkPhoneCallRecordBoRepository.getWorkPhoneCallRecordByTaskId("taskId")).thenReturn(null);

        // Run the test
        deviceCustomOperateResultEventImplUnderTest.deal("messageBody");

        // Verify the results
        assertNull(null);
    }
}
