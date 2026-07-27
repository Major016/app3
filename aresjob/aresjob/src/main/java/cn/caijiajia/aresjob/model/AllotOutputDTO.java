package cn.caijiajia.aresjob.model;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import lombok.Data;

import java.util.List;

@Data
public class AllotOutputDTO {

    /**
     * 被分配者
     */
    private Long beAllot;

    /**
     * 分配结果
     */
    private List<PlcCaseInfo> allotResult;

}
