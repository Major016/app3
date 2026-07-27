package cn.fintecher.fplms.service.executors;

import cn.fintecher.fplms.entity.managentment.OutSourceCompany;
import cn.fintecher.fplms.service.model.request.OutSourceBatchRecordRequest;
import cn.fintecher.fplms.service.repository.OutSourceBatchRecordRepository;
import cn.fintecher.fplms.service.repository.OutSourceCompanyRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class OutsourceFileExecutorTest {

    @Mock
    private OutSourceCompanyRepository outSourceCompanyRepository;

    @Mock
    private OutSourceBatchRecordRepository batchRecordRepository;

    @InjectMocks
    private OutsourceFileExecutor outsourceFileExecutor;

    private OutSourceBatchRecordRequest outSourceBatchRecordRequest;
    private OutSourceCompany outSourceCompany;

    @Before
    public void setUp() {
        outSourceBatchRecordRequest = new OutSourceBatchRecordRequest();
        outSourceBatchRecordRequest.setCompanyId(1L);
        outSourceBatchRecordRequest.setBatchNo("batchNo");
        outSourceBatchRecordRequest.setCompanyName("companyName");

        outSourceCompany = new OutSourceCompany();
        outSourceCompany.setId(1L);
        outSourceCompany.setArchive(0);
        outSourceCompany.setSftpHost("sftpHost");
    }

    @Test
    public void testExecuteWhenCompanyIsInvalid() {
        when(outSourceCompanyRepository.findById(any(Long.class))).thenReturn(Optional.empty());

        outsourceFileExecutor.execute(outSourceBatchRecordRequest);

        verify(batchRecordRepository, times(1)).updateByBatchNo(anyString(), any(), anyString(), anyString());
    }

    @Test
    public void testExecuteWhenCompanyIsValid() {
        when(outSourceCompanyRepository.findById(any(Long.class))).thenReturn(Optional.of(outSourceCompany));

        outsourceFileExecutor.execute(outSourceBatchRecordRequest);

    }


}