package cn.fintecher.fplms.common.utils;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.concurrent.Callable;

public class RequestHeaderUtil {

    public static String getHeaderInfo(HttpServletRequest request){
        try{
            return String.format("Request uri:%s,method:%s,header:%s",request.getRequestURL(),request.getMethod(),parseRequestHeaders(request));
        }catch (Exception e){

        }
        return "";
    }

    public static String parseRequestHeaders (HttpServletRequest request) {
        StringBuilder stringBuilder = new StringBuilder();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String name  = headerNames.nextElement();
            String value = request.getHeader(name);
            stringBuilder.append(name).append("=").append(value).append(";");
        }
        return stringBuilder.toString();
    }
}
