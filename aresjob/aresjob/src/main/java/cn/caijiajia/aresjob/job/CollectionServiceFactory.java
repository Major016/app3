package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.sync.SyncDataAbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CollectionServiceFactory
 *
 * @author: feiyang.duan
 * @date: 2022/11/7 4:41 PM
 * @description: 工厂类
 */
@Component
public class CollectionServiceFactory {

    @Autowired
    private Map<String, CollectionAbstractService> serviceMap;
    @Autowired
    private Map<String, SyncDataAbstractService> syncDataServiceMap;

    public CollectionAbstractService getServiceByJobType(String jobType) {
        return serviceMap.get(jobType);
    }

    public SyncDataAbstractService getServiceByBusinessName(String jobType) {
        return syncDataServiceMap.get(jobType);
    }


}
