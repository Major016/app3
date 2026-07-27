package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.managentment.InnerssoUser;
import cn.fintecher.fplms.service.repository.InnerssoUserRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Optional;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class InnerssoServiceTest {
    @Mock
    InnerssoUserRepository innerssoUserRepository;
    @InjectMocks
    InnerssoService innerssoService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetInnerssoUser() throws Exception {
        when(innerssoUserRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        InnerssoUser result = innerssoService.getInnerssoUser("userName");
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme