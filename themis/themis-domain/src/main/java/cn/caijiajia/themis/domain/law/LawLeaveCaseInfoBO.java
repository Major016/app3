package cn.caijiajia.themis.domain.law;

import lombok.Data;

import java.io.Serializable;

/**
 * 留案案件
 *
 * @author shijianpeng
 */
@Data
public class LawLeaveCaseInfoBO implements Serializable {
    private static final long serialVersionUID = -4792646658618968674L;
    /**
     * uid
     */
    private String uid;
    /**
     * 客户姓名
     */
    private String cusNam;
}
