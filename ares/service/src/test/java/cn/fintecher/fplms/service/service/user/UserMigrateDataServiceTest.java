package cn.fintecher.fplms.service.service.user;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.dto.UserMigrateDataInputDTO;
import cn.fintecher.fplms.service.dto.UserMigratePublicDataDTO;
import cn.fintecher.fplms.service.model.request.UserMigrateDataRequest;
import cn.fintecher.fplms.service.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.Map;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UserMigrateDataServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private Map<String, AbstractUserMigrateDataHandler> userMigrateDataProcessorBeanChainMap;

    @InjectMocks
    private UserMigrateDataService userMigrateDataService;

    private UserMigrateDataRequest userMigrateDataRequest;
    private UserMigrateDataInputDTO userMigrateDataInputDTO;
    private UserMigratePublicDataDTO userMigratePublicDataDTO;

    @Before
    public void setUp() {
        userMigrateDataRequest = new UserMigrateDataRequest();
        userMigrateDataRequest.setSourceUserName("sourceUser");
        userMigrateDataRequest.setTargetUserName("targetUser");
        userMigrateDataRequest.setMigrateDataTypeList(Collections.emptyList());

        userMigrateDataInputDTO = new UserMigrateDataInputDTO();
        userMigrateDataInputDTO.setSourceUserName("sourceUser");
        userMigrateDataInputDTO.setTargetUserName("targetUser");
        userMigrateDataInputDTO.setMigrateDataTypeList(Collections.emptyList());

        userMigratePublicDataDTO = new UserMigratePublicDataDTO();
        userMigratePublicDataDTO.setSourceUser(new User());
        userMigratePublicDataDTO.setTargetUser(new User());
        userMigratePublicDataDTO.setUserModel(new UserModel());
    }

    @Test
    public void testMigrateDataWhenNoExceptions() {
        // Arrange
        when(userRepository.findOneByUserName(anyString())).thenReturn(new User());

        // Act
        userMigrateDataService.migrateData(userMigrateDataRequest, new UserModel());

        // Assert
        verify(userRepository, times(2)).findOneByUserName(anyString());
    }

    @Test(expected = CjjClientException.class)
    public void testMigrateDataWhenSourceUserNotFound() {
        // Arrange
        when(userRepository.findOneByUserName("sourceUser")).thenReturn(null);

        // Act
        userMigrateDataService.migrateData(userMigrateDataRequest, new UserModel());
    }

    @Test(expected = CjjClientException.class)
    public void testMigrateDataWhenTargetUserNotFound() {
        // Arrange
        when(userRepository.findOneByUserName("sourceUser")).thenReturn(new User());
        when(userRepository.findOneByUserName("targetUser")).thenReturn(null);

        // Act
        userMigrateDataService.migrateData(userMigrateDataRequest, new UserModel());
    }

    @Test
    public void testMigrateDataWhenInputIsValidThenCompletesSuccessfully() {
        // Arrange
        when(userRepository.findOneByUserName(anyString())).thenReturn(new User());

        // Act
        userMigrateDataService.migrateData(userMigrateDataRequest, new UserModel());

        // Assert
        verify(userRepository, times(2)).findOneByUserName(anyString());
    }

    @Test(expected = CjjClientException.class)
    public void testMigrateDataWhenSourceUserDoesNotExistThenThrowsException() {
        // Arrange
        when(userRepository.findOneByUserName("sourceUser")).thenReturn(null);

        // Act
        userMigrateDataService.migrateData(userMigrateDataRequest, new UserModel());
    }

    @Test(expected = CjjClientException.class)
    public void testMigrateDataWhenTargetUserDoesNotExistThenThrowsException() {
        // Arrange
        when(userRepository.findOneByUserName("sourceUser")).thenReturn(new User());
        when(userRepository.findOneByUserName("targetUser")).thenReturn(null);

        // Act
        userMigrateDataService.migrateData(userMigrateDataRequest, new UserModel());
    }
}