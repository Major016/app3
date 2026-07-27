package cn.fintecher.fplms.service.service.casedistribute.allotv2.factory;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.handler.AlgorithmAbstractHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: AlgorithmHandlerFactory
 *
 * @author: feiyang.duan
 * @date: 2022/8/29 10:30 PM
 * @description: 算法执行器工厂
 */
@Component
public class AlgorithmHandlerFactory {
    @Autowired
    private Map<String, AlgorithmAbstractHandler> handlerMap;

    public AlgorithmAbstractHandler getHandlerMap(String algorithm) {
        AlgorithmHandlerEnum[] enums = AlgorithmHandlerEnum.values();
        for (AlgorithmHandlerEnum e : enums) {
            if (Objects.equals(e.getAlgorithm(), algorithm)) {
                return handlerMap.get(e.getHandler());
            }
        }
        throw new CjjClientException(500, "找不到" + algorithm + "的算法执行器");
    }
}
