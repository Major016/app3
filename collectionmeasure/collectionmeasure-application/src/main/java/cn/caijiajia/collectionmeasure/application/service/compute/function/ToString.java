package cn.caijiajia.collectionmeasure.application.service.compute.function;

import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.type.AviatorObject;
import com.googlecode.aviator.runtime.type.AviatorString;

import java.util.Map;

public class ToString extends AbstractFunction {

    @Override
    public AviatorObject call(Map<String, Object> env, AviatorObject arg1, AviatorObject arg2) {
        Object originValue = arg1.getValue(env);
        Object defaultValue = arg2.getValue(env);
        boolean isNull = null == originValue || originValue.toString().length() == 0;
        return new AviatorString(isNull ? defaultValue.toString() : originValue.toString());
    }

    @Override
    public String getName() {
        return "objects.toString";
    }

}