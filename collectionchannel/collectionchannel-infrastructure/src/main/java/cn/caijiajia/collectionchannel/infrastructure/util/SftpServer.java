package cn.caijiajia.collectionchannel.infrastructure.util;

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
public class SftpServer {

    private String username;

    private String password;

    private String host;

    private Integer port;

    /**
     * collection访问的aftp根目录
     * avaya文件直接存放到该文件夹下
     * 要存放其他类型文件，建议增加目录
     */
    private String path;

    private String newpath;

}
