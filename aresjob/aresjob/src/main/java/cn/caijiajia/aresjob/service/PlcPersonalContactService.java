package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoExample;
import cn.caijiajia.aresjob.ares.domain.PlcPersonalContact;
import cn.caijiajia.aresjob.ares.domain.PlcPersonalContactExample;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcPersonalContactMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class PlcPersonalContactService {
    @Autowired
    public PlcPersonalContactMapper plcPersonalContactMapper;

    @Autowired
    private Configs configs;

    public List<PlcPersonalContact> queryByCaseNumbers(List<String> customerNos){
        PlcPersonalContactExample ex1 = new PlcPersonalContactExample();
        ex1.createCriteria().andCaseNumberIn(customerNos);
        List<PlcPersonalContact> list = plcPersonalContactMapper.selectByExample(ex1);
        return  list;
    }
    public List<PlcPersonalContact> queryByCaseNumberAndContValueAndContactRelation(String caseNumber,String contValue,String contactRelation){
        PlcPersonalContactExample ex1 = new PlcPersonalContactExample();
        ex1.createCriteria().andCaseNumberEqualTo(caseNumber).andContValueEqualTo(contValue).andContactRelationEqualTo(contactRelation);
        List<PlcPersonalContact> list = plcPersonalContactMapper.selectByExample(ex1);
        return  list;
    }

    /**
     * 转换号码类型
     *
     * @param originContactRelation 源号码类型
     * @return 转换(翻译)出ares的号码类型
     */
    public String convertContactRelation(String originContactRelation) {
        Map<String, String> phoneTypeConvertMap = configs.getPhoneTypeConvertMap();
        String newContactRelation = phoneTypeConvertMap.get(originContactRelation);
        return StringUtils.isNotBlank(newContactRelation) ? newContactRelation : originContactRelation;
    }

    /**
     * 批量保存
     * @param casePersonalContacts casePersonalContacts
     */
    public void batchInsert(List<PlcPersonalContact> casePersonalContacts) {
        plcPersonalContactMapper.plcBatchInsert(casePersonalContacts);
    }

    /**
     * 插入
     * @param personalContact personalContact
     */
    public void insert(PlcPersonalContact personalContact) {
        plcPersonalContactMapper.plcOneInsert(personalContact);
    }

    /**
     * 批量更新
     * @param casePersonalContactUpdate casePersonalContactUpdate
     */
    public void batchUpdate(List<PlcPersonalContact> casePersonalContactUpdate){
        plcPersonalContactMapper.plcBatchUpdate(casePersonalContactUpdate);
    }

    /**
     * 更新
     * @param personalContact personalContact
     */
    public void update(PlcPersonalContact personalContact){
        plcPersonalContactMapper.plcOneUpdate(personalContact);
    }
}
