package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcOutSourceFtpCustomerInfo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlcOutSourceFtpCustomerInfoExtMapper {
    int batchInsert(List<PlcOutSourceFtpCustomerInfo> list);
}