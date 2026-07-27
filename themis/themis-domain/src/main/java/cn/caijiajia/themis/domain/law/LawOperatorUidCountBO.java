package cn.caijiajia.themis.domain.law;

import lombok.Data;

import java.io.Serializable;

/**
 * 按操作人统计uid数量
 *
 * @author Claude Code
 */
@Data
public class LawOperatorUidCountBO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人名称
     */
    private String operatorName;

    /**
     * uid统计数量(去重)
     */
    private Long uidCount;
}
