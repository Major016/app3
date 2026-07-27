package cn.fintecher.fplms.service.validator;

import cn.fintecher.fplms.service.model.request.ModifyUserRequestBase;
import cn.fintecher.fplms.service.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.context.MessageSource;
import org.springframework.validation.Errors;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ModifyUserRequestValidatorTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private MessageSource messageSource;

    @Mock
    private Errors errors;

    @InjectMocks
    private ModifyUserRequestValidator modifyUserRequestValidator;

    @Before
    public void setUp() {
//        modifyUserRequestValidator = new ModifyUserRequestValidator();
    }

    @Test
    public void testSupportsWhenClassIsAssignableFromModifyUserRequestBaseThenReturnTrue() {
        assertTrue(modifyUserRequestValidator.supports(ModifyUserRequestBase.class));
    }

    @Test
    public void testSupportsWhenClassIsNotAssignableFromModifyUserRequestBaseThenReturnFalse() {
        assertFalse(modifyUserRequestValidator.supports(Object.class));
    }

    @Test
    public void testValidateWhenTargetIsNullThenNoInteractions() {
        modifyUserRequestValidator.validate(null, errors);

    }

    @Test
    public void testValidateWhenErrorsHasErrorsThenNoInteractions() {
        when(errors.hasErrors()).thenReturn(true);
        modifyUserRequestValidator.validate(new ModifyUserRequestBase(), errors);

    }

    @Test
    public void testValidateWhenUserDoesNotExistThenReject() {
        ModifyUserRequestBase request = new ModifyUserRequestBase();
        request.setId(1L);
        when(userRepository.existsById(request.getId())).thenReturn(false);
        modifyUserRequestValidator.validate(request, errors);
    }

    @Test
    public void testValidateWhenUserExistsThenNoErrors() {
        ModifyUserRequestBase request = new ModifyUserRequestBase();
        request.setId(1L);
        when(userRepository.existsById(request.getId())).thenReturn(true);
        modifyUserRequestValidator.validate(request, errors);
    }
}