package cn.fintecher.fplms.service.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.entity.domain.PlcCallRecordExt;
import cn.fintecher.fplms.service.repository.PlcCallRecordExtendRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class PlcCallRecordExtendServiceTest {
    @Mock
    PlcCallRecordExtendRepository plcCallRecordExtendRepository;
    @Mock
    DistributedLock distributedLock;
    @InjectMocks
    PlcCallRecordExtendService plcCallRecordExtendService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSavePlcCallRecordExtend() throws Exception {
        when(plcCallRecordExtendRepository.countCaseCallId(anyString())).thenReturn(Integer.valueOf(0));
        when(distributedLock.tryLock(anyString())).thenReturn(true);

        plcCallRecordExtendService.savePlcCallRecordExtend(new PlcCallRecordExt());
        verify(distributedLock).unlock(anyString());
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme