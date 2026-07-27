package cn.caijiajia.themis.application.service.general;

import cn.caijiajia.themis.application.manager.general.TransferSubjectManager;
import cn.caijiajia.themis.dto.vo.system.DictVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 债权主体
 *
 * @author shijianpeng
 */
@Service
public class TransferSubjectService {
    @Resource
    private TransferSubjectManager transferSubjectManager;

    /**
     * 获取法诉债权主体
     *
     * @return List<DictVO>
     */
    public List<DictVO> getTransferSubject() {
        Map<String, String> codeDescMap = transferSubjectManager.getTransferSubjectMap();
        if (codeDescMap == null) {
            return Collections.emptyList();
        }
        List<DictVO> dictVOList = new ArrayList<>();
        codeDescMap.forEach((code, desc) -> {
            DictVO dictVO = new DictVO();
            dictVO.setName(desc);
            dictVO.setCode(code);
            dictVOList.add(dictVO);
        });
        return dictVOList;
    }

    /**
     * 获取法诉债权主体描述
     *
     * @param code code
     * @return String
     */
    public String getTransferSubjectDesc(String code) {
        Map<String, String> codeDescMap = transferSubjectManager.getTransferSubjectMap();
        if (codeDescMap == null) {
            return code;
        }
        return codeDescMap.getOrDefault(code, code);
    }

}
