package cn.fintecher.fplms.service.service.node;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInMsg;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInSlot;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WorkCallInSavePlcCallRecordNodeTest {

    @Spy
    @InjectMocks
    private WorkCallInSavePlcCallRecordNode node;

    @Mock
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private MobileAccountRepository mobileAccountRepository;

    @Test
    public void testProcess_UsesCurrentSimPhone() throws Exception {
        WorkCallInMsg msg = new WorkCallInMsg();
        msg.setCallId("callId");
        msg.setPhone("13000000000");
        msg.setDeviceId("device001");
        msg.setCallInTime(new Date());

        WorkCallInSlot slot = new WorkCallInSlot();
        slot.setRequestData(msg);
        doReturn(slot).when(node).getSlot();

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setCurrentSimSlot(2);
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setMobileNumber2("13900139000");

        when(plcCallRecordReposittory.findByCallId("callId")).thenReturn(null);
        when(mobileAccountRepository.findmobileAccountByDeviceId("device001")).thenReturn(mobileAccount);

        node.process();

        ArgumentCaptor<PlcCallRecord> captor = ArgumentCaptor.forClass(PlcCallRecord.class);
        verify(plcCallRecordReposittory).save(captor.capture());
        Assert.assertEquals("13900139000", captor.getValue().getDnis());
        Assert.assertEquals("13900139000", slot.getCurrentSimPhone());
        Assert.assertEquals("9000", slot.getSimPhoneTail());
        verify(distributedLock).lock(anyString());
        verify(distributedLock).unlock(anyString());
    }
}
