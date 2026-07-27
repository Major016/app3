package cn.caijiajia.aresjob.configuration;

import lombok.Data;

import java.io.Serializable;

/**
 * TianJinBinHaiConfig
 *
 * @author shijianpeng
 */
@Data
public class TianJinBinHaiConfig implements Serializable {
    private static final long serialVersionUID = -2009528113720506889L;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 邮件发送trigger
     */
    private String emailTrigger;
    /**
     * 邮件发送exchange
     */
    private String emailExchange;

    /**
     * Sftp地址
     */
    private String sftpHost;
    /**
     * Sftp端口
     */
    private String sftpPort;
    /**
     * Sftp账号
     */
    private String sftpAccount;
    /**
     * Sftp密码
     */
    private String sftpPassword;
    /**
     * Sftp文件路径
     */
    private String sftpPath;
    /**
     * Sftp单个小文件大小
     */
    private Integer sftpFileDataSize;
}
