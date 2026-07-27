package cn.caijiajia.aresplus.dto.resp.notary;

import lombok.Data;

/**
 * @author admin
 */
@Data
public class NotaryServiceCancelResponse extends NotaryModel{

     /**
     * 业务状态
     */
     private String busStatus;


     /**
     * 业务标识
     */
    private String busId;


    /**
     * 公证书链接，已出证状态返回公证书URL地址
     */
    private String notarizationUrl;


    /**
     * 状态描述，常用语公证核查阶段审核不通过的原因返回
     */
    private String description;
}
