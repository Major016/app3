package cn.caijiajia.aresplus.domain.bo;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * CaseScreenAssistInitMsg
 *
 * @author shijianpeng
 */
@Data
public class CaseScreenAssistInitMsg implements Serializable {
    private static final long serialVersionUID = 112954526397006413L;
    /**
     * 会话Id
     */
    private String sessionId;
    /**
     * Uid
     */
    private String uid;
    /**
     * 经办Id
     */
    private String helperId;
    /**
     * 参数
     */
    private Map<String, Object> variables;
}
