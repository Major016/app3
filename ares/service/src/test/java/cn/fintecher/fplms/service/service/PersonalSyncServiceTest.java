package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.Personal;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.EnterpriseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalRepository;
import cn.fintecher.fplms.service.repository.PersonalTempRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

/**
 * @author
 */
public class PersonalSyncServiceTest {
    @Mock
    AsyncSubService asyncSubService;
    @Mock
    PersonalTempRepository personalTempRepository;
    @Mock
    PersonalRepository personalRepository;
    @Mock
    EnterpriseInfoRepository enterpriseInfoRepository;

    @InjectMocks
    PersonalSyncService personalSyncService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInitPersonalInfo() throws Exception {
        Map<String, Personal> result = personalSyncService.initPersonalInfo(new HashMap<String, String>() {{
            put("personalPhone", "personalPhone");
        }});
    }

    @Test
    public void testMergeStat() throws Exception {
        personalSyncService.mergeStat(new HashMap<String, Personal>() {{
            put("personalMap", new Personal());
        }});
    }

    @Test
    public void testCreateDataModel() throws Exception {
        SyncBaseDataModel result = personalSyncService.createDataModel();
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme