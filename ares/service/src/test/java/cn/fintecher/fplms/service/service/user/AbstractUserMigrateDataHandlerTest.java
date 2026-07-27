package cn.fintecher.fplms.service.service.user;

import cn.fintecher.fplms.service.dto.UserMigrateDataInputDTO;
import cn.fintecher.fplms.service.dto.UserMigrateDataOutputDTO;
import cn.fintecher.fplms.service.dto.UserMigratePrivateDataDTO;
import cn.fintecher.fplms.service.dto.UserMigratePublicDataDTO;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class AbstractUserMigrateDataHandlerTest extends AbstractUserMigrateDataHandler {

    private UserMigrateDataInputDTO inputData;

    @Before
    public void setUp() {
        inputData = new UserMigrateDataInputDTO();
    }

    @Test
    public void testIsSupportWhenInputDataContainsMigrateDataTypeThenReturnTrue() {
        // Arrange
        inputData.setMigrateDataTypeList(Arrays.asList(MigrateDataType.MONTH_ALLOCATED_REC));

        // Act
        boolean result = isSupport(inputData);

        // Assert
        assertTrue(result);
    }

    @Test
    public void testIsSupportWhenInputDataDoesNotContainMigrateDataTypeThenReturnFalse() {
        // Arrange
        inputData.setMigrateDataTypeList(Collections.emptyList());

        // Act
        boolean result = isSupport(inputData);

        // Assert
        assertFalse(result);
    }

    @Override
    protected MigrateDataType getMigrateDataType() {
        return MigrateDataType.MONTH_ALLOCATED_REC;
    }

    @Override
    protected List<MigrateDataErrorCode> checkAndPreparePrivateData(UserMigratePublicDataDTO publicData, UserMigratePrivateDataDTO privateData, UserMigrateDataInputDTO inputData) {
        return null;
    }

    @Override
    protected void migrateData(UserMigratePublicDataDTO publicData, UserMigratePrivateDataDTO privateData, UserMigrateDataInputDTO inputData, UserMigrateDataOutputDTO outputData) {
    }
}