package cn.fintecher.fplms.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * @author
 * Created by LLWL Xi`an Team
 * Author iCloud
 * Data: 4/16/14
 */
public class IpAddressUtil {
    private static final Logger logger = LoggerFactory.getLogger(IpAddressUtil.class);

    private IpAddressUtil() {
    }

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
