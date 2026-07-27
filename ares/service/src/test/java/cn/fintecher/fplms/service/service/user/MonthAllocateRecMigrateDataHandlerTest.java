package cn.fintecher.fplms.service.service.user;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.MonthAllocatedRecord;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.dto.UserMigrateDataInputDTO;
import cn.fintecher.fplms.service.dto.UserMigrateDataOutputDTO;
import cn.fintecher.fplms.service.dto.UserMigratePrivateDataDTO;
import cn.fintecher.fplms.service.dto.UserMigratePublicDataDTO;
import cn.fintecher.fplms.service.repository.HandleRepository;
import cn.fintecher.fplms.service.repository.MonthAllocatedRecRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class MonthAllocateRecMigrateDataHandlerTest {

    @Mock
    MonthAllocatedRecRepository monthAllocatedRecRepository;
    @Mock
    HandleRepository handleRepository;
    @InjectMocks
    MonthAllocateRecMigrateDataHandler monthAllocateRecMigrateDataHandler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testCheckAndPreparePrivateData() throws Exception {
        when(monthAllocatedRecRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(handleRepository.findRuleCodeByUserId(anyLong())).thenReturn(new HashSet<String>(Arrays.asList("findRuleCodeByUserIdResponse")));
        when(handleRepository.findAll(any(Predicate.class))).thenReturn(null);

        User user = new User();
        user.setId(1L);
        UserMigratePublicDataDTO userMigratePublicDataDTO = new UserMigratePublicDataDTO();
        userMigratePublicDataDTO.setTargetUser(user);
        userMigratePublicDataDTO.setSourceUser(user);
        List<AbstractUserMigrateDataHandler.MigrateDataErrorCode> result = monthAllocateRecMigrateDataHandler.checkAndPreparePrivateData(userMigratePublicDataDTO, new UserMigratePrivateDataDTO(), new UserMigrateDataInputDTO());
    }

    @Test
    public void testMigrateData() throws Exception {
//        when(monthAllocatedRecRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(handleRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));

        User user = new User();
        UserModel userModel = new UserModel();
        UserMigratePublicDataDTO userMigratePublicDataDTO = new UserMigratePublicDataDTO();
        userMigratePublicDataDTO.setTargetUser(user);
        userMigratePublicDataDTO.setSourceUser(user);
        userMigratePublicDataDTO.setUserModel(userModel);

        MonthAllocatedRecord monthAllocatedRecord = new MonthAllocatedRecord();
        UserMigratePrivateDataDTO userMigratePrivateDataDTO = new UserMigratePrivateDataDTO();
        userMigratePrivateDataDTO.setSourceMonthAllocatedRecList(new ArrayList<>());
        userMigratePrivateDataDTO.setTargetMonthAllocatedRecList(Collections.singletonList(monthAllocatedRecord));
        monthAllocateRecMigrateDataHandler.migrateData(userMigratePublicDataDTO, userMigratePrivateDataDTO, new UserMigrateDataInputDTO(), new UserMigrateDataOutputDTO());
    }

    @Test
    public void testGetMigrateDataType() throws Exception {
        AbstractUserMigrateDataHandler.MigrateDataType result = monthAllocateRecMigrateDataHandler.getMigrateDataType();
    }

    @Test
    public void testIsSupport() throws Exception {
        boolean result = monthAllocateRecMigrateDataHandler.isSupport(new UserMigrateDataInputDTO());
    }

    @Test
    public void testTryMigrateData() throws Exception {
        User user = new User();
        user.setId(1L);
        UserMigratePublicDataDTO userMigratePublicDataDTO = new UserMigratePublicDataDTO();
        userMigratePublicDataDTO.setTargetUser(user);
        userMigratePublicDataDTO.setSourceUser(user);
        monthAllocateRecMigrateDataHandler.tryMigrateData(userMigratePublicDataDTO, new UserMigrateDataInputDTO(), new UserMigrateDataOutputDTO());
    }
}