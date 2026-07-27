package cn.caijiajia.aresplus.dto.req.notary;


import lombok.Data;

import java.util.List;

/**
 * 补充执⾏证书材料
 *
 * @author shijianpeng
 */
@Data
public class NotaryMaterialAppendReq {
    /**
     * 公证业务ID
     */
    private String busId;

    /**
     * 申请执⾏证书补充的证明材料⽂件标识数组
     */
    private List<String> fileIdList;
}
