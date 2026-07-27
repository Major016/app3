package cn.caijiajia.aresjob.feign.collectionengine.req;

import lombok.Data;

import java.util.Map;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RunBizFlowReq
 *
 * @author: feiyang.duan
 * @date: 2022/11/9 8:58 PM
 * @description: 客户跑策略入参
 */
@Data
public class RunDecisionReq {
    private String tenant;
    private String bizSerial;
    private String uid;
    private String bizKey;
    private Map<String, Object> facts;
}
