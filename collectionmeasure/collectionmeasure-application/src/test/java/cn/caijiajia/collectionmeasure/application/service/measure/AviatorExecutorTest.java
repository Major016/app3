package cn.caijiajia.collectionmeasure.application.service.measure;

import cn.caijiajia.collectionmeasure.application.service.compute.AviatorExecutor;
import cn.caijiajia.collectionmeasure.application.service.compute.ComputeContextInfo;
import cn.caijiajia.collectionmeasure.application.utils.StringConvertUtil;
import cn.caijiajia.collectionmeasure.domain.enums.CommonFlag;
import junit.framework.TestCase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AviatorExecutorTest extends TestCase {

    public void test(){
        Map<String,Object> evn = new HashMap<String,Object>(){{
            put("x",2);
            put("y",4);
            put("z",8);
        }};
        BigDecimal ret = AviatorExecutor.executeBigDecimal(ComputeContextInfo.builder().expression("sum(x,y,z,h)").paramsMap(evn).build());
        assert ret.compareTo(BigDecimal.ZERO) > 0;
    }

//    public void testCompile(){
//        assert CommonFlag.YES.name().equals(AviatorExecutor.compileExp(ComputeContextInfo.builder().expression("1*y+duanshao_yan1-10").build()));
//    }

    public void testPatternExp(){
        String expStr = "'ax'+10* 'bn'*5+'ax+3";
        System.out.println(StringConvertUtil.expStrContainsAllCode(expStr, StringConvertUtil.str2List("ax,bn",",")));
        String pattern = "\\'[^']*\\'";
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(expStr);
        List<String> expCodeList = new ArrayList<>();
        while (m.find()){
            expCodeList.add(m.group().replaceAll("'",""));
        }
        assert expCodeList.size() > 0;
    }

    public void testString() {
        Map<String, Object> evn = new HashMap<String, Object>() {{
            put("x", "队列A");
        }};
        String ret = AviatorExecutor.executeString(
                ComputeContextInfo.builder().expression("x == \"队列A\" ? \"是10%\":\"否\"").paramsMap(evn).build()
        );
        assert "是10%".equals(ret);
    }

    public void testBigDecimalDivide() {
        Map<String, Object> evn = new HashMap<String, Object>() {{
            put("x", 1);
            put("z", new BigDecimal(6));
        }};
        String ret = AviatorExecutor.executeString(
                ComputeContextInfo.builder().expression("x / z == 0 ? \"是10%\":\"否\"").paramsMap(evn).build()
        );
        assert "否".equals(ret);
    }

    public void testBigDecimalDivide2() {
        Map<String, Object> evn = new HashMap<String, Object>() {{
            put("x", 1);
            put("z", new BigDecimal(6));
        }};
        String ret = AviatorExecutor.executeString(
                ComputeContextInfo.builder().expression("x / z").paramsMap(evn).build()
        );
        assert "0.166667".equals(ret);
    }

    public void testIntDivide() {
        Map<String, Object> evn = new HashMap<String, Object>() {{
            put("99de257819344101bfba7129ba32fb70", 1);
            put("Aa99de25781934410aA", 6);
        }};
        String ret = AviatorExecutor.executeString(
                ComputeContextInfo.builder().expression("Aa99de25781934410aA").paramsMap(evn).build()
        );
        System.out.println(ret);
    }



}