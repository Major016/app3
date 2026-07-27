package cn.caijiajia.themis.domain.asset;

import lombok.Data;

/**
 * AssetEvidenceSftpInfoBO
 *
 * @author shijianpeng
 */
@Data
public class AssetEvidenceSftpInfoBO {
    private Long id;
    private String orderNo;
    private String uid;
    private String cusNam;
    private String fileType;
    private String fileName;
    private String ossUrl;
    private String ossBukNam;
}
