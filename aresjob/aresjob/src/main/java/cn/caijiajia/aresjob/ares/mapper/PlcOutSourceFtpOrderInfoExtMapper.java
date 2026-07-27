package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcOutSourceFtpOrderInfo;
import cn.caijiajia.aresjob.ares.domain.PlcOutSourceFtpOrderInfoExample;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface PlcOutSourceFtpOrderInfoExtMapper {
    int batchInsert(List<PlcOutSourceFtpOrderInfo> list);
}