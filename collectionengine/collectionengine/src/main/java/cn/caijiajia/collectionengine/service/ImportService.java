package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.entity.ImportModel;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface ImportService {

    void preCheck(Map<String, Object> extendMap);

    void importCheck(ImportModel data, Integer rowIndex, Map<String, Object> extendMap);

    void saveDate();

    void hasErrorMsg();

    void clear();
}
