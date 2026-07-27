package cn.caijiajia.aresplus.dto.req.notary;

import lombok.Data;

/**
 * 文件信息查询
 */
@Data
public class NotaryFileInfoReq {
    private String name;
    private String ip;

    private Long id;
}
