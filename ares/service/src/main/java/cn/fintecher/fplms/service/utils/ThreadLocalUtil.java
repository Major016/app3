package cn.fintecher.fplms.service.utils;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;

import java.util.concurrent.Callable;

/**
 * ThreadLocalUtil
 *
 * @author shijianpeng
 */
public class ThreadLocalUtil {

    /**
     * wrapperUserUid
     *
     * @param callable callable
     * @param userUid  userUid
     * @return V
     */
    public static <V> V wrapperUserUid(Callable<V> callable, String userUid) throws Exception {
        String uid = ParameterThreadLocal.getUid();
        ParameterThreadLocal.setUid(userUid);
        try {
            return callable.call();
        } finally {
            ParameterThreadLocal.setUid(uid);
        }
    }

    /**
     * wrapperUserUidAndTimeOut
     *
     * @param callable callable
     * @param userUid  userUid
     * @param timeOut  timeOut
     * @return V
     */
    public static <V> V wrapperUserUidAndTimeOut(Callable<V> callable, String userUid, int timeOut) throws Exception {
        String uid = ParameterThreadLocal.getUid();
        Integer readTimeout = HttpClientThreadLocal.getReadTimeout();
        Integer connectTimeout = HttpClientThreadLocal.getConnectTimeout();
        ParameterThreadLocal.setUid(userUid);
        HttpClientThreadLocal.setReadTimeout(timeOut);
        HttpClientThreadLocal.setConnectTimeout(timeOut);
        try {
            return callable.call();
        } finally {
            ParameterThreadLocal.setUid(uid);
            HttpClientThreadLocal.setReadTimeout(readTimeout);
            HttpClientThreadLocal.setConnectTimeout(connectTimeout);
        }
    }

    /**
     * wrapperTimeOut
     *
     * @param callable callable
     * @param timeOut  timeOut
     * @return V
     */
    public static <V> V wrapperTimeOut(Callable<V> callable, int timeOut) throws Exception {
        Integer readTimeout = HttpClientThreadLocal.getReadTimeout();
        Integer connectTimeout = HttpClientThreadLocal.getConnectTimeout();
        HttpClientThreadLocal.setReadTimeout(timeOut);
        HttpClientThreadLocal.setConnectTimeout(timeOut);
        try {
            return callable.call();
        } finally {
            HttpClientThreadLocal.setReadTimeout(readTimeout);
            HttpClientThreadLocal.setConnectTimeout(connectTimeout);
        }
    }

}
