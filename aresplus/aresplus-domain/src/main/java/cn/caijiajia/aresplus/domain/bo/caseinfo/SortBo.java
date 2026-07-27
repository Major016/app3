package cn.caijiajia.aresplus.domain.bo.caseinfo;

import lombok.Data;

import java.io.Serializable;

/**
 * 排序
 *
 * @author shijianpeng
 */
@Data
public class SortBo implements Serializable {
    private static final long serialVersionUID = 1257966123665240481L;
    /**
     * 字段
     */
    private String field;
    /**
     * 排序
     */
    private String order;
}
