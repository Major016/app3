package cn.caijiajia.themis.dto.bo.mediate;

import lombok.Data;

import java.io.Serializable;

/**
 * 调解案件查询消息
 *
 * @author shijianpeng
 */
@Data
public class MedCaseSearchBo implements Serializable {
    private static final long serialVersionUID = 1271357496806768702L;
    /**
     * 调解案件号
     */
    private String medNo;
}