package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 停催消息
 *
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CaseStopMsg implements Serializable {
    private static final long serialVersionUID = 3535252972004899308L;
    /**
     * 客户号
     */
    private String caseNumber;
}
