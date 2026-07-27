package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.OutSourceCustomer;
import cn.fintecher.fplms.entity.domain.OutSourceCustomerTemp;
import cn.fintecher.fplms.service.repository.OutSourceCustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * The type Out source service.
 */
@Service
public class OutSourceService {

    @Autowired
    private OutsourceSyncService outsourceSyncService;

    @Autowired
    private OutSourceCustomerRepository outSourceCustomerRepository;
    /**
     * Out source ftp.
     *
     * @param batchNo the batch no
     */
    @Transactional(rollbackFor = Exception.class)
    public void outSourceFtp(String batchNo){

        //初始化信息
        OutSourceCustomerTemp customerTemp = new OutSourceCustomerTemp();
        customerTemp.setBatchNo(batchNo);

        //初始化userModel
        UserModel userModel = new UserModel();
        userModel.setUserId(0L);
        userModel.setUserName("system");
        userModel.setRealName("system");
        userModel.setIsSystem(Boolean.TRUE);

        List<OutSourceCustomer>  infos = outSourceCustomerRepository.findInfoByBatchNo(batchNo);
        for(int i=0;i<infos.size();i++){
            customerTemp = new OutSourceCustomerTemp();
            customerTemp.setBatchNo(batchNo);
            customerTemp.setUid(infos.get(i).getUid());
            customerTemp.setCaseNumber(infos.get(i).getCaseNumber());
            customerTemp.setTenantCode(infos.get(i).getTenantCode());
            //异步处理客户信息和订单信息
            outsourceSyncService.handleOutsourceData(Collections.singletonList(customerTemp),userModel);
        }

    }
}
