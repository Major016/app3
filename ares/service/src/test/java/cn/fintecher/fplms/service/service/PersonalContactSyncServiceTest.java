package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.PersonalAddressRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.PersonalContactTempRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Map;


/**
 * @author
 */
public class PersonalContactSyncServiceTest {
    @Mock
    AsyncSubService asyncSubService;
    @Mock
    PersonalContactTempRepository personalContactTempRepository;
    @Mock
    PersonalContactRepository personalContactRepository;
    @Mock
    PersonalAddressRepository personalAddressRepository;

    @InjectMocks
    PersonalContactSyncService personalContactSyncService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInitPersonalContact() throws Exception {
        Map<String, String> result = personalContactSyncService.initPersonalContact();
    }

    @Test
    public void testCreateDataModel() throws Exception {
        SyncBaseDataModel result = personalContactSyncService.createDataModel();
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme