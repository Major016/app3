package cn.caijiajia.aresjob.job.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * Ares自动登出Context
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AresAutoLogoutContext extends CollectionContext {
    /**
     * UserId
     */
    private List<String> userIdList;
}
