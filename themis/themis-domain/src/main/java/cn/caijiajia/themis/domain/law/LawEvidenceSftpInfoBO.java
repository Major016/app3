package cn.caijiajia.themis.domain.law;

import lombok.Data;

/**
 * The type Law evidence sftp info bo.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/17
 */
@Data
public class LawEvidenceSftpInfoBO {
    private String orderNo;
    private String uid;
    private String cusNam;
    private String fileType;
    private String fileName;
    private String ossUrl;
    private String ossBukNam;
}
