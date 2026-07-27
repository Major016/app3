package cn.caijiajia.collection.service.ftp;

import cn.caijiajia.collection.bo.ftp.FtpServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

/**
 *
 * @author changyong
 * @date 2018/9/11 | 下午2:24
 *
 * @Description:
 *
 * ftp服务器对接
 *
 */
@Service
@Slf4j
public class FtpService {

    public static void main(String[] args) {
        FtpSession f = new FtpSession("122.112.161.49", 5101, "ftpuser", "ccms@1qazxsw2");
        try {
            if (f.open()) {
                // 远程路径为相对路径
//                f.mkDir("/apps/server/ccmsbatchfile/input/issue/20200428");
                List fileNameList = f.getFileNameList("/huanbei/20200428");
                f.put("/Users/changyong/woyang","woyang","/huanbei/20200428");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            f.close();
        }
    }

    /**
     * 上传流到sftp中
     * @param ftpServer
     * @param inputStream
     * @param ftpFolder
     * @param ftpFileName
     */
    public void uploadForIs(FtpServer ftpServer, InputStream inputStream, String ftpFolder, String ftpFileName) {
        FtpSession f = new FtpSession(ftpServer);

        try {
            if (f.open()) {
                f.put(inputStream, ftpFileName, ftpFolder);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                f.close();
            } catch (Exception e) {
            }
        }

    }

}
