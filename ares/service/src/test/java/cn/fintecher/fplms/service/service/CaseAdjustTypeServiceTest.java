package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseAdjustType;
import cn.fintecher.fplms.entity.domain.QCaseAdjustType;
import cn.fintecher.fplms.service.model.request.AddAdjustTypeRequest;
import cn.fintecher.fplms.service.repository.CaseAdjustTypeRepository;
import cn.fintecher.fplms.service.repository.UserTagRepository;
import com.querydsl.core.BooleanBuilder;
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
public class CaseAdjustTypeServiceTest {

    @Mock
    private CaseAdjustTypeRepository caseAdjustTypeRepository;

    @Mock
    private UserTagRepository userTagRepository;

    @InjectMocks
    private CaseAdjustTypeService caseAdjustTypeService;

    private AddAdjustTypeRequest request;
    private UserModel userModel;
    private BooleanBuilder builder;

    @Before
    public void setUp() {
        request = new AddAdjustTypeRequest();
        request.setName("TestName");
        request.setStatus(CommonState.ENABLED);

        userModel = new UserModel();
        userModel.setUserId(1L);
        userModel.setHandCode("TestCode");
        userModel.setRealName("TestUser");

        builder = new BooleanBuilder();
        QCaseAdjustType qCaseAdjustType = QCaseAdjustType.caseAdjustType;
        builder.and(qCaseAdjustType.name.eq(request.getName()));
    }

    @Test(expected = CjjClientException.class)
    public void testAddAdjustTypeWhenNameExistsThenThrowsException() {
        // Arrange
        when(caseAdjustTypeRepository.findOne(builder)).thenReturn(Optional.of(new CaseAdjustType()));

        // Act
        caseAdjustTypeService.addAdjustType(request, userModel);

        // Assert is in the @Test annotation - expecting CjjClientException
    }

    @Test
    public void testAddAdjustTypeWhenNameIsNewThenSavesNewAdjustType() {
        // Arrange
        when(caseAdjustTypeRepository.findOne(builder)).thenReturn(Optional.empty());

        // Act
        caseAdjustTypeService.addAdjustType(request, userModel);

        // Assert
        verify(caseAdjustTypeRepository, times(1)).save(any(CaseAdjustType.class));
    }
}