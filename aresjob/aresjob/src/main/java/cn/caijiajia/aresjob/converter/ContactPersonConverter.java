package cn.caijiajia.aresjob.converter;

import cn.caijiajia.aresjob.ares.domain.PlcCaseResultInfo;
import cn.caijiajia.aresjob.ares.domain.PlcPersonalContact;
import cn.caijiajia.aresjob.ares.domain.PlcUser;
import cn.caijiajia.aresjob.ares.domain.PlcUserChangeLog;
import cn.caijiajia.aresjob.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushCustomerContactInfoDi;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.mapstruct.*;

import java.util.Map;
import java.util.Objects;

/**
 * ContactPersonConverter
 *
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ContactPersonConverter {

    /**
     * toPlcContactPersonInfo
     *
     * @param source AdsAppCollectPushCustomerContactInfoDi
     * @return PlcPersonalContact
     */
    @Mapping(target = "caseNumber", source = "customerNo")
    @Mapping(target = "contName", source = "contactName")
    @Mapping(target = "contValue", source = "contactValue")
    PlcPersonalContact toPlcContactPersonInfo(AdsAppCollectPushCustomerContactInfoDi source);
}
