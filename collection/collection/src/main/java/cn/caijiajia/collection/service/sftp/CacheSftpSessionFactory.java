package cn.caijiajia.collection.service.sftp;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.pool2.ObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;

/**
 * Created by admin on 17/6/21.
 */
@Slf4j
public class CacheSftpSessionFactory {

    private ObjectPool<SftpSession> pool;

    public CacheSftpSessionFactory(String username, String password, String host, int port) {
        GenericObjectPoolConfig config = new GenericObjectPoolConfig();

        config.setMaxWaitMillis(4 * 60 * 1000);
        config.setMaxIdle(100);
        config.setMaxTotal(200);
        config.setMinIdle(8);

        pool = new GenericObjectPool<>(new SftpSessionFactory(username, password, host, port), config);
    }

    public SftpSession getSftpSession() {
        try {
            SftpSession sftpSession = pool.borrowObject();

            if (sftpSession.isOpen()) {
                return sftpSession;
            } else {
                sftpSession.close();
                sftpSession.connect();
                return sftpSession;
            }
//            pool.invalidateObject(sftpSession);
//
//            return getSftpSession();
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    public void returnSession(SftpSession sftpSession) {
        try {
            pool.returnObject(sftpSession);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }
}
