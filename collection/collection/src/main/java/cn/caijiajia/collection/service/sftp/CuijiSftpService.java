package cn.caijiajia.collection.service.sftp;

import cn.caijiajia.collection.bo.sftp.CuijiSftpServer;
import cn.caijiajia.collection.configuration.Configs;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Map;

/**
 *
 * @author changyong
 * @date 2018/9/11 | 下午2:24
 *
 * @Description:
 *
 * avaya文件处理使用sftp 服务器上传下载功能实现
 *
 */
@Service
@Slf4j
public class CuijiSftpService {

    @Autowired
    private Configs configs;

    private Map<String, CacheSftpSessionFactory> sftpSessionFactoryMap = Maps.newHashMap();

    public CacheSftpSessionFactory initSession(String username) {
        CuijiSftpServer cuijiSftpServer = configs.getCuijiSftpServer();

        CuijiSftpServer.SftpAccount sftpAccount = cuijiSftpServer.getSftpAccount().get(username);

        CacheSftpSessionFactory cacheSftpSessionFactory = new CacheSftpSessionFactory(sftpAccount.getUsername(),
                sftpAccount.getPassword(), sftpAccount.getHost(), sftpAccount.getPort());
        sftpSessionFactoryMap.put(username, cacheSftpSessionFactory);

        return cacheSftpSessionFactory;
    }

    public CacheSftpSessionFactory getSession(String username) {
        CacheSftpSessionFactory sftpSessionFactory = sftpSessionFactoryMap.get(username);

        if (sftpSessionFactory == null) {
            sftpSessionFactory = initSession(username);
        }

        return sftpSessionFactory;
    }

    public InputStream get(String username, String filePath) {

        CacheSftpSessionFactory sftpSessionFactory = getSession(username);

        SftpSession session = sftpSessionFactory.getSftpSession();
        InputStream inputStream = null;
        try {
            CuijiSftpServer cuijiSftpServer = configs.getCuijiSftpServer();

            CuijiSftpServer.SftpAccount sftpAccount = cuijiSftpServer.getSftpAccount().get(username);
            inputStream = session.get(sftpAccount.getPath1()+filePath);
        } catch (Exception e) {
            log.error("sftp下载文件{}异常：", filePath, e);
        }finally {
            sftpSessionFactory.returnSession(session);
        }

        return inputStream;
    }

}
