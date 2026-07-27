package cn.caijiajia.collection.bo.ftp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * created by cy
 * sftp信息
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class FtpServer {

    private String username;

    private String password;

    private String host;

    private Integer port;

}
