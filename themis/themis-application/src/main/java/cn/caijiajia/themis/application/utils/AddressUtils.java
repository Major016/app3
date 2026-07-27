package cn.caijiajia.themis.application.utils;

import cn.caijiajia.themis.domain.constant.Constants;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;

/**
 * AddressUtils
 *
 * @author shijianpeng
 */
public class AddressUtils {

    /**
     * 获取IP地址
     *
     * @param request request
     * @return String
     */
    public static String getIpAddr(HttpServletRequest request) {
        // 获取请求主机IP地址
        String ip = request.getHeader("X-Real-IP");
        if (StringUtils.isNotBlank(ip) && !Constants.UN_KNOWN.equalsIgnoreCase(ip)) {
            return ip;
        }
        // 通过请求头获取
        ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.isNotBlank(ip) && !Constants.UN_KNOWN.equalsIgnoreCase(ip)) {
            int index = ip.indexOf(Constants.COMMA_EN);
            if (index != -1) {
                return ip.substring(0, index);
            } else {
                return ip;
            }
        }
        // 通过请求头获取
        ip = request.getHeader("Proxy-Client-IP");
        if (StringUtils.isNotBlank(ip) && !Constants.UN_KNOWN.equalsIgnoreCase(ip)) {
            return ip;
        }
        // 通过请求头获取
        ip = request.getHeader("WL-Proxy-Client-IP");
        if (StringUtils.isNotBlank(ip) && !Constants.UN_KNOWN.equalsIgnoreCase(ip)) {
            return ip;
        }
        // 通过请求头获取
        ip = request.getHeader("HTTP_CLIENT_IP");
        if (StringUtils.isNotBlank(ip) && !Constants.UN_KNOWN.equalsIgnoreCase(ip)) {
            return ip;
        }
        // 通过请求头获取
        ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        if (StringUtils.isNotBlank(ip) && !Constants.UN_KNOWN.equalsIgnoreCase(ip)) {
            return ip;
        }
        ip = request.getRemoteAddr();
        return ip;
    }

}
