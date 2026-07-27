package cn.caijiajia.aresjob.feign.collectionengine.client;

import cn.caijiajia.aresjob.feign.collectionengine.req.RunDecisionReq;
import cn.caijiajia.aresjob.feign.collectionengine.vo.RunDecisionVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CollectionEngineFeignClient
 *
 * @author: feiyang.duan
 * @date: 2022/11/9 8:55 PM
 * @description: CE接口
 */
@Service
@FeignClient(name = "collectionengine", path = "/collectionengine")
public interface CollectionEngineFeignClient {

    @PostMapping("runbizflow")
    RunDecisionVO runDecision(RunDecisionReq req);
}
