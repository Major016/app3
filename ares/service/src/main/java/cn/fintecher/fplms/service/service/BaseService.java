package cn.fintecher.fplms.service.service;


import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.HashSet;


/**
 *
 */
public class BaseService {
    final Logger log = LoggerFactory.getLogger(this.getClass());
    //
    public SyncBaseDataModel createDataModel() {

        SyncBaseDataModel syncErpDataModel = new SyncBaseDataModel();
        syncErpDataModel.setPersonalSet(new HashSet<>());
        syncErpDataModel.setEnterpriseInfoSet(new HashSet<>());
        syncErpDataModel.setContactSet(new HashSet<>());
        syncErpDataModel.setAddressSet(new HashSet<>());
        syncErpDataModel.setLoanInfoSet(new HashSet<>());
        syncErpDataModel.setCaseInfoSet(new HashSet<>());
        syncErpDataModel.setCaseInfoRecordSet(new HashSet<>());
        syncErpDataModel.setCaseTurnRecordSet(new HashSet<>());
        syncErpDataModel.setEnginePushRecordSet(new HashSet<>());

        syncErpDataModel.setAllPersonalMap(new HashMap<>());
        syncErpDataModel.setStrMap(new HashMap<>());
        return syncErpDataModel;
    }
}
