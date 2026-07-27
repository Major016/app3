package cn.caijiajia.collection.service.restruct;

import cn.caijiajia.collection.amque.domain.TCustomerPhoneInfo;
import cn.caijiajia.collection.amque.domain.TCustomerPhoneInfoExample;
import cn.caijiajia.collection.amque.mapper.TCustomerPhoneInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class TCustomerPhoneInfoService {
    @Autowired
    private TCustomerPhoneInfoMapper tCustomerPhoneInfoMapper;

    public TCustomerPhoneInfo getByCustId(Long custId) {
        TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
        example.createCriteria()
                .andCustIdEqualTo(custId)
                .andIsCellPhoneEqualTo("Y")
                .andIsDefaultEqualTo("Y")
                .andIsAvailableEqualTo("Y")
                .andIsDeletedEqualTo("N");
        List<TCustomerPhoneInfo> tCustomerPhoneInfoList = tCustomerPhoneInfoMapper.selectByExample(example);
        String mobile = null;
        if (CollectionUtils.isNotEmpty(tCustomerPhoneInfoList)) {
            return tCustomerPhoneInfoList.get(0);
        }
        return null;
    }

}
