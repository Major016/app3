package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.LoanInfoRepository;
import cn.fintecher.fplms.service.repository.LoanTempRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author
 */
public class LoanSyncServiceTest {
    @Mock
    AsyncSubService asyncSubService;
    @Mock
    LoanTempRepository loanTempRepository;
    @Mock
    LoanInfoRepository loanInfoRepository;

    @InjectMocks
    LoanSyncService loanSyncService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInitLoanInfo() throws Exception {
        loanSyncService.initLoanInfo();
    }

    @Test
    public void testCreateDataModel() throws Exception {
        SyncBaseDataModel result = loanSyncService.createDataModel();
    }
}