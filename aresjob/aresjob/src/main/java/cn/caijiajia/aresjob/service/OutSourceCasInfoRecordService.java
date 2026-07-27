package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordExtMapper;
import cn.caijiajia.aresjob.util.SplitIndexUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;


/**
 * 委外分配通过-将客户信息插入plc_case_info_record
 *
 * @Author: chenyuhu
 * @Date: 2021/8/19 15:34
 * @Description: 代码搬迁，后续改为mybatis
 */
@Service
@Slf4j
public class OutSourceCasInfoRecordService {

    @Autowired
    private PlcCaseInfoRecordExtMapper plcCaseInfoRecordExtMapper;

    public void saveOutCaseInfoRecord(List<PlcCaseInfoRecord> caseInfoRecords) {
        if (caseInfoRecords.isEmpty()) {
            //没有数据就跳出
            return;
        }
        List<List<PlcCaseInfoRecord>> lists = SplitIndexUtil.groupListByQuantity(caseInfoRecords, 500);
        for (List<PlcCaseInfoRecord> list : lists) {
            try {
                this.batchInsertCaseInfoRecords(caseInfoRecords);
            } catch (Exception e) {
                log.error("批量保存失败,开始单个保存", e);
                list.forEach(caseInfoRecord -> this.batchInsertCaseInfoRecords(Collections.singletonList(caseInfoRecord)));
            }
        }

    }


    private void batchInsertCaseInfoRecords(List<PlcCaseInfoRecord> list) {
        plcCaseInfoRecordExtMapper.batchInsert(list);
    }
}
