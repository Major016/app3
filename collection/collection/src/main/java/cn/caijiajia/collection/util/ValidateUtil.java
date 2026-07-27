package cn.caijiajia.collection.util;

import cn.caijiajia.collection.bo.BeanValidMsg;
import com.google.common.base.Function;
import com.google.common.collect.FluentIterable;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.List;
import java.util.Set;

public class ValidateUtil {

    public static <T> List<BeanValidMsg> validate(T obj) {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        Set<ConstraintViolation<T>> constraintViolations = validator.validate(obj);
        return FluentIterable.from(constraintViolations).transform(new Function<ConstraintViolation<T>, BeanValidMsg>() {
            @Override
            public BeanValidMsg apply(ConstraintViolation<T> input) {
                return BeanValidMsg.builder()
                        .field(input.getPropertyPath().toString())
                        .desc(input.getMessage())
                        .build();
            }
        }).toList();

    }

}