package cn.caijiajia.textengine.acl.kbcore;

import cn.caijiajia.textengine.acl.req.kbcore.KnowledgeResourceSearchReq;
import cn.caijiajia.textengine.acl.resp.kbcore.KbCoreListBaseResp;
import cn.caijiajia.textengine.acl.resp.kbcore.KnowledgeResourceItem;
import cn.caijiajia.textengine.util.MonitorMetricsReport;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 知识库库
 *
 * @author yaosongbing
 **/
@Component
@Slf4j
public class KbCoreAcl {

    @Autowired
    private KbcoreFeignClient kbcoreFeignClient;

    @Resource
    private MonitorMetricsReport monitorMetricsReport;



    /**
     * 查询只是库
     *
     * @param searchReq searchReq
     * @return List<KnowledgeResourceItem>
     */
    public List<KnowledgeResourceItem> searchResources(KnowledgeResourceSearchReq searchReq) {
        try {
            KbCoreListBaseResp<KnowledgeResourceItem> knowledgeResourceItemList = kbcoreFeignClient.searchResources(searchReq);
            if (Objects.isNull(knowledgeResourceItemList) || CollectionUtils.isEmpty(knowledgeResourceItemList.getDataList())) {
                return Collections.emptyList();
            }

            return knowledgeResourceItemList.getDataList();
        } catch (Exception e) {
            monitorMetricsReport.errorReport("search_resources_error");
            log.error("[KbCoreAcl][searchResources] searchReq = {},Exception", JSON.toJSONString(searchReq), e);
            return Collections.emptyList();
        }
    }

}
