package cn.caijiajia.collectioncore.common.req.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompensationOrgAndStaffRequest {

    private String orgOrStaffRequestList;

    private Map<String, String> syncStaffMap;

    private String role;

}
