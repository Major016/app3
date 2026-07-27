package cn.caijiajia.collection.service;

import cn.caijiajia.collection.domain.ApiLog;
import cn.caijiajia.collection.mapper.ApiLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ApiLogService {

    @Autowired
    private ApiLogMapper apiLogMapper;

    public void saveApiLog(ApiLog apiLog) {
        apiLogMapper.save(apiLog);
    }

}
