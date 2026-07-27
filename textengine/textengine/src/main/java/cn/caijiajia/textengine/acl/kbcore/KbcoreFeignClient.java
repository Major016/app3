package cn.caijiajia.textengine.acl.kbcore;

import cn.caijiajia.textengine.acl.req.kbcore.KnowledgeResourceSearchReq;
import cn.caijiajia.textengine.acl.resp.kbcore.KbCoreListBaseResp;
import cn.caijiajia.textengine.acl.resp.kbcore.KnowledgeResourceItem;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 知识库
 *
 * @author yaosongbing
 **/
@FeignClient(value = "kbcore", path = "/kbcore")
public interface KbcoreFeignClient {

    /**
     * 知识库检索
     *
     * @param searchReq searchReq
     * @return KbCoreBaseResp<List < KnowledgeResourceItem>>
     */
    @PostMapping(value = "/search/resources")
    KbCoreListBaseResp<KnowledgeResourceItem> searchResources(@RequestBody KnowledgeResourceSearchReq searchReq);

}
