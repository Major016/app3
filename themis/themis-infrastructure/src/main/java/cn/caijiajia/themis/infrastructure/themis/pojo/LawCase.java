package cn.caijiajia.themis.infrastructure.themis.pojo;

import lombok.Data;

import java.io.Serializable;

/**
 * LawCase
 *
 * @author shijianpeng
 */
@Data
public class LawCase implements Serializable {
    private static final long serialVersionUID = -1768878237323070561L;
    /**
     * lawCaseInfo
     */
    private LawCaseInfo lawCaseInfo;
    /**
     * lawCaseExtraInfo
     */
    private LawCaseExtraInfo lawCaseExtraInfo;
}
