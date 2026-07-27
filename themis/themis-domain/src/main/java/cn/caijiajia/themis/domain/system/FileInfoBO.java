package cn.caijiajia.themis.domain.system;

import lombok.Data;

import java.io.Serializable;

/**
 * FileInfoBO
 *
 * @author shijianpeng
 */
@Data
public class FileInfoBO implements Serializable {
    private static final long serialVersionUID = 8438083543754532968L;
    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 文件内容[Base64]
     */
    private String fileBase64;
}
