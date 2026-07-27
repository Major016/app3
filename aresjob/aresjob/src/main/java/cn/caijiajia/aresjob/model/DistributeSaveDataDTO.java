package cn.caijiajia.aresjob.model;

import cn.caijiajia.aresjob.ares.domain.PlcAssistAllotResult;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * DistributeSaveDataDTO
 *
 * @author shjiianpeng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DistributeSaveDataDTO implements Serializable {
    private static final long serialVersionUID = -4682907518636858896L;
    /**
     * 分案结果是否成功
     */
    private Boolean distributeResult;

    /**
     * 协催分案结果(包含失败、成功)
     */
    private List<PlcAssistAllotResult> insertPlcAssistAllotResultList;

    // 仅成功时有
    /**
     * 要更新的案件分案记录
     */
    private List<PlcCaseInfoRecord> updatePlcCaseInfoRecordList;
    /**
     * 要写入的流水
     */
    private List<PlcCaseTurnRecord> insertPlcCaseTurnRecordList;
}
