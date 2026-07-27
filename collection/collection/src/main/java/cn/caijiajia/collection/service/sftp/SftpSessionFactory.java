package cn.caijiajia.collection.service.sftp;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.UserInfo;
import org.apache.commons.pool2.BasePooledObjectFactory;
import org.apache.commons.pool2.PooledObject;
import org.apache.commons.pool2.impl.DefaultPooledObject;

/**
 * Created by admin on 17/6/21.
 */
public class SftpSessionFactory extends BasePooledObjectFactory<SftpSession> {

    private JSch jsch;

    private String username;

    private String password;

    private int port;

    private String host;


    public SftpSessionFactory(String username, String password, String host, int port) {
        this.username = username;
        this.password = password;
        this.host = host;
        this.port = port;

        jsch = new JSch();
    }

    public SftpSession getSftpSession() {
        try {
            Session session = jsch.getSession(username, host, port);
            session.setPassword(password);
            session.setTimeout(60000);
            session.setUserInfo(new LocalUserInfo());

            return new SftpSession(session);
        } catch (JSchException e) {
            throw new CjjServerException(e);
        }
    }

    @Override
    public SftpSession create() throws Exception {
        return getSftpSession();
    }

    @Override
    public void destroyObject(PooledObject<SftpSession> p) throws Exception {
        p.getObject().close();
    }

    @Override
    public boolean validateObject(PooledObject<SftpSession> p) {
        SftpSession sftpSession = p.getObject();

        return sftpSession.isOpen();
    }

    @Override
    public PooledObject<SftpSession> wrap(SftpSession sftpSession) {
        return new DefaultPooledObject<>(sftpSession);
    }

    private class LocalUserInfo implements UserInfo {
        private static final String PASSPHRASE = "1qaz@WSX";

        @Override
        public String getPassphrase() {
            return PASSPHRASE;
        }

        @Override
        public String getPassword() {
            return null;
        }

        @Override
        public boolean promptPassword(String message) {
            return true;
        }

        @Override
        public boolean promptPassphrase(String message) {
            return true;
        }

        @Override
        public boolean promptYesNo(String message) {
            return true;
        }

        @Override
        public void showMessage(String message) {
        }
    }
}
