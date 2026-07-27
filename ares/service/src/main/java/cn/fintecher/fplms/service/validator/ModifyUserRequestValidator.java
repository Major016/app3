package cn.fintecher.fplms.service.validator;

import cn.fintecher.fplms.service.model.request.ModifyUserRequestBase;
import cn.fintecher.fplms.service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import java.util.Locale;
import java.util.Objects;

/**
 * @Author: qijigui
 * @Date: 2018-09-19 14:05
 * @Description:
 */
@Component("modifyUserRequestValidator")
public class ModifyUserRequestValidator implements Validator {

    @Autowired
    UserRepository userRepository;
    @Autowired
    private MessageSource messageSource;

    @Override
    public boolean supports(Class<?> aClass) {
        return ModifyUserRequestBase.class.isAssignableFrom(aClass);
    }

    @Override
    public void validate(@Nullable Object target, Errors errors) {
        if (errors.hasErrors()) {
            return;
        }
        if (Objects.isNull(target)) {
            return;
        }
        ModifyUserRequestBase request = (ModifyUserRequestBase) target;

        if (!userRepository.existsById(request.getId())) {
            errors.reject("id", messageSource.getMessage("user.id.not.exist", null, Locale.CHINA));
        }
    }
}
