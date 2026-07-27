package cn.caijiajia.themis.domain.system;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The type Sftp server.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SftpServer {
    /**
     * 用户名
     */
    private String username;
    /**
     * 密码
     */
    private String password;
    /**
     * host
     */
    private String host;
    /**
     * port
     */
    private Integer port;
    /**
     * 连接超时时间(单位:毫秒)
     */
    private Integer connectTimeout;
    /**
     * Socket超时时间，数据传输超时控制(单位:毫秒)
     */
    private Integer socketTimeout;
    /**
     * 心跳间隔时间(单位:毫秒)
     */
    private Integer serverAliveInterval;
    /**
     * 心跳失败最大次数
     */
    private Integer serverAliveCountMax;
}
