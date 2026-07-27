package cn.caijiajia.collectionmeasure.application.service.compute;

import cn.caijiajia.collectionmeasure.application.service.compute.function.Nvl;
import cn.caijiajia.collectionmeasure.application.service.compute.function.StringNumbersSum;
import cn.caijiajia.collectionmeasure.application.service.compute.function.Sum;
import cn.caijiajia.collectionmeasure.application.service.compute.function.ToString;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.domain.enums.CommonFlag;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.googlecode.aviator.AviatorEvaluator;
import com.googlecode.aviator.Options;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
public final class AviatorExecutor {
    static {
        AviatorEvaluator.setOption(Options.TRACE_EVAL, true);
        AviatorEvaluator.setOption(Options.ALWAYS_PARSE_FLOATING_POINT_NUMBER_INTO_DECIMAL, true);
        AviatorEvaluator.addFunction(new Nvl());
        AviatorEvaluator.addFunction(new Sum());
        AviatorEvaluator.addFunction(new StringNumbersSum());
        AviatorEvaluator.addFunction(new ToString());
    }

    private AviatorExecutor(){}

    /**
     * 编译表达式
     * @param context 上下文对象
     * @return
     */
    public static String compileExp(ComputeContextInfo context){
        String compileRes = CommonFlag.YES.name();
        try {
            Object result = execute(context);
            if (result == null) {
                compileRes = "公式不完整或不符合，请重新修改";
            }
            log.info("公式请求{}编译成功,result={}", JSONObject.toJSON(context), result);
        }catch (RuntimeException rex) {
            compileRes = "公式编译错误：" + rex.getMessage();
            log.warn("公式请求{}编译错误", JSONObject.toJSON(context), rex);
        }
        return compileRes;
    }

    /**
     * 执行结果
     * @param context 上下文对象
     * @return
     */
    public static Object execute(ComputeContextInfo context){
        Object result = AviatorEvaluator.execute(context.getExpression(), context.getParamsMap(), context.isCached());
        log.info("Aviator执行context={},result={}", JSONObject.toJSON(context),result);
        return result;
    }

    /**
     * 执行结果，返回boolean类型
     * @param context 上下文对象
     * @return
     */
    public static boolean executeBoolean(ComputeContextInfo context){
        return (Boolean) execute(context);
    }

    /**
     * 执行结果，返回double类型
     * @param context 上下文对象
     * @return
     */
    public static double executeDouble(ComputeContextInfo context){
        return Double.valueOf(execute(context).toString());
    }

    /**
     * 执行结果，返回BigDecimal类型
     * @param context 上下文对象
     * @return
     */
    public static BigDecimal executeBigDecimal(ComputeContextInfo context) {
        Object result = execute(context);
        if (!(result instanceof BigDecimal)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "计算返回值不是预期类型！");
        }
        return (BigDecimal) result;
    }

    /**
     * 执行结果，返回BigDecimal类型
     *
     * @param context 上下文对象
     * @return String
     */
    public static String executeString(ComputeContextInfo context) {
        Object obj = execute(context);
        if (obj instanceof BigDecimal) {
            return BigDecimalUtil.getString((BigDecimal) obj);
        }
        if (obj instanceof String) {
            return (String) obj;
        }
        return String.valueOf(obj);
    }

}