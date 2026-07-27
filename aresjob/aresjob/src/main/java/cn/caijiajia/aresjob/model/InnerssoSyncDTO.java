package cn.caijiajia.aresjob.model;

import cn.caijiajia.aresjob.feign.idaas.vo.StaffInfo;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 北森同步
 *
 * @author shijianpeng
 */
@Data
public class InnerssoSyncDTO {
    /**
     * 北森同步配置
     */
    private InnerssoConfigDTO innerssoConfigDTO;
    /**
     * 组织信息
     */
    private Map<String, String> orgIdAndOrgNameMap;
    /**
     * 员工信息
     */
    private List<StaffInfo> staffInfoList = new ArrayList<>();
}
