package cn.caijiajia.collection.common.utils;

import cn.caijiajia.collection.common.constant.annotation.EnumValid;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * 枚举校验器，校验参数是否是目标枚举里的值
 * @author xiongzixuan.
 * @date 2021/4/9.
 */
public class EnumValidator implements ConstraintValidator<EnumValid, String> {

    private EnumValid constraintAnnotation;

    @Override
    public void initialize(EnumValid constraintAnnotation) {
        this.constraintAnnotation = constraintAnnotation;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        boolean result = false;
        Class<?> enumCls = constraintAnnotation.target();
        // target为枚举，并且value有值才进行校验
        if (enumCls.isEnum() && (StringUtils.isNotBlank(value))) {
            Object[] enumConstants = enumCls.getEnumConstants();
            for (Object enumConstant : enumConstants) {
                if (enumConstant.toString().equals(value)) {
                    result = true;
                    break;
                }
            }
        } else {
            result = true;
        }
        return result;
    }
}
