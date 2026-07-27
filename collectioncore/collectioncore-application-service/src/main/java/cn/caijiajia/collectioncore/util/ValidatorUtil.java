package cn.caijiajia.collectioncore.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

/**
 * 校验工具
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ValidatorUtil {

    public static final ValidatorFactory VALIDATOR_FACTORY;

    public static final Validator VALIDATOR;


    static {
        VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
        VALIDATOR = VALIDATOR_FACTORY.getValidator();
    }

    /**
     * 参数校验
     *
     * @param t   t
     * @param <T> T
     */
    public static <T> void validate(T t) {
        String validMsg = validateStr(t);
        if (StringUtils.isNotBlank(validMsg)) {
            throw new CjjServerException(1001, validMsg);
        }
    }


    /**
     * 参数校验
     *
     * @param t   t
     * @param <T> T
     * @return T
     */
    public static <T> String validateStr(T t) {
        for (ConstraintViolation<T> tConstraintViolation : VALIDATOR.validate(t)) {
            if (StringUtils.isNotBlank(tConstraintViolation.getMessage())) {
                return tConstraintViolation.getMessage();
            }
        }
        return StringUtils.EMPTY;
    }

}
