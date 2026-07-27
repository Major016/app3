package cn.caijiajia.aresjob.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Ip
 *
 * @author shijianpeng
 */
public class IpUtils {
    private static final Logger logger = LoggerFactory.getLogger(IpUtils.class);

    /**
     * 获取本地Ip
     *
     * @return String
     */
    public static String getHostAddress() {
        InetAddress inetAddress = null;
        try {
            inetAddress = Inet4Address.getLocalHost();
        } catch (UnknownHostException e) {
            logger.info("get Server Ip error", e);
        }
        if (inetAddress == null) {
            return null;
        }
        return inetAddress.getHostAddress();
    }

}
