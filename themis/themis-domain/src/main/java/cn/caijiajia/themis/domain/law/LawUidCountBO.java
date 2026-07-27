package cn.caijiajia.themis.domain.law;

import lombok.Data;

import java.io.Serializable;

/**
 * byUid统计
 *
 * @author shijianpeng
 */
@Data
public class LawUidCountBO implements Serializable {
    private static final long serialVersionUID = -8860056086634088268L;
    /**
     * Uid
     */
    private String uid;
    /**
     * 订单号统计
     */
    private Long orderNoCount;
}
