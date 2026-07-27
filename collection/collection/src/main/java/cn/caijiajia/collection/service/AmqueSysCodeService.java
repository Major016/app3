package cn.caijiajia.collection.service;

import cn.caijiajia.collection.amque.domain.TSysCode;
import cn.caijiajia.collection.amque.domain.TSysCodeExample;
import cn.caijiajia.collection.amque.mapper.TSysCodeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class AmqueSysCodeService {

    @Autowired
    private TSysCodeMapper tSysCodeMapper;

    public List<TSysCode> getAmqueSysCode(String codeCategory) {
        TSysCodeExample tSysCodeExample = new TSysCodeExample();
        tSysCodeExample.createCriteria().andCodeCategoryEqualTo(codeCategory);
        List<TSysCode> tSysCodes = tSysCodeMapper.selectByExample(tSysCodeExample);
        return tSysCodes;
    }
}
