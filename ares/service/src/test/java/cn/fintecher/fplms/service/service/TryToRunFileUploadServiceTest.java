package cn.fintecher.fplms.service.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.response.TryRunAllotDataSource;
import cn.fintecher.fplms.service.model.response.TryToRunAllotDetail;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class TryToRunFileUploadServiceTest {

    @Mock
    OssService ossService;
    @Mock
    AllotDataSourceService allotDataSourceService;
    @Mock
    BatchJobStatusRepository batchJobStatusRepository;
    @InjectMocks
    TryToRunFileUploadService tryToRunFileUploadService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testUploadTryFile() throws Exception {
        when(ossService.uploadFile(anyString(), anyString(), any(File.class))).thenReturn(true);
        when(allotDataSourceService.tryRunAllotDataSources(anyString(), any(List.class))).thenReturn(Arrays.<TryRunAllotDataSource>asList(new TryRunAllotDataSource()));
        when(batchJobStatusRepository.findBatchJobStatus()).thenReturn("findBatchJobStatusResponse");

        tryToRunFileUploadService.uploadTryFile(Long.valueOf(1), new HashMap<String, List<User>>() {{
            put("userMap", Arrays.<User>asList(new User()));
        }}, Arrays.<TryToRunAllotDetail>asList(new TryToRunAllotDetail()), Arrays.asList("ruleCodes"));
    }

    @Test
    public void testUploadUserInfo() throws Exception {
        when(ossService.uploadFile(anyString(), anyString(), any(File.class))).thenReturn(true);

        tryToRunFileUploadService.uploadUserInfo(new HashMap<String, List<User>>() {{
            put("userMap", Arrays.<User>asList(new User()));
        }}, Long.valueOf(1));
    }

    @Test
    public void testUploadAllotDetail() throws Exception {
        when(ossService.uploadFile(anyString(), anyString(), any(File.class))).thenReturn(true);

        tryToRunFileUploadService.uploadAllotDetail(Arrays.<TryToRunAllotDetail>asList(new TryToRunAllotDetail()), Long.valueOf(1));
    }

    @Test
    public void testUploadAllotDataSource() throws Exception {
        when(ossService.uploadFile(anyString(), anyString(), any(File.class))).thenReturn(true);

        tryToRunFileUploadService.uploadAllotDataSource(Arrays.<TryRunAllotDataSource>asList(new TryRunAllotDataSource()), Long.valueOf(1));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme