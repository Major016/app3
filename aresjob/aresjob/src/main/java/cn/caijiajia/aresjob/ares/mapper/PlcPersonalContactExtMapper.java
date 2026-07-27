package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcPersonalContact;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlcPersonalContactExtMapper {

    void insertBatch(List<PlcPersonalContact> plcPersonalContacts);

    void updateBatch(List<PlcPersonalContact> plcPersonalContacts);
}