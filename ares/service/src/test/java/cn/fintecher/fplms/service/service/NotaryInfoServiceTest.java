package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.PlcNotaryInfo;
import cn.fintecher.fplms.service.repository.PlcNotaryInfoRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class NotaryInfoServiceTest {
    @Mock
    NotaryTimelineService notaryTimelineService;
    @Mock
    PlcNotaryInfoRepository plcNotaryInfoRepository;
    @InjectMocks
    NotaryInfoService notaryInfoService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testCaseClose() throws Exception {
        when(plcNotaryInfoRepository.findByOrderNoInAndStatusNotIn(any(List.class), any(List.class))).thenReturn(Arrays.<PlcNotaryInfo>asList(new PlcNotaryInfo()));

        notaryInfoService.caseClose(Arrays.asList("orderNoList"));
        verify(notaryTimelineService).insert(any(List.class), anyString(), anyString());
        verify(plcNotaryInfoRepository).caseClose(any(List.class));
    }
}