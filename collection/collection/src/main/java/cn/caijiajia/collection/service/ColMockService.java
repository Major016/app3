package cn.caijiajia.collection.service;

import cn.caijiajia.collection.domain.ColOutsourceTaskMock;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMockMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 *
 */
@Service
@Slf4j
public class ColMockService {

    @Autowired
    private ColOutsourceTaskMockMapper colOutsourceTaskMockMapper;

    public void saveMockData(List<ColOutsourceTaskMock> colOutsourceTaskMockList) {
        try {
            colOutsourceTaskMockMapper.batchInsert(colOutsourceTaskMockList);
        } catch (Exception e) {
            log.warn("插入mock数据异常：", e);
        }
    }

}
