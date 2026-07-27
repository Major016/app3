package cn.caijiajia.themis.application.manager.med;

import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseTurnRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseTurnRecord;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 调解案件
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MedCaseTurnRecordManager {
    @Resource
    private MedCaseTurnRecordDAO medCaseTurnRecordDAO;
    @Resource
    private Configs configs;

    /**
     * 批量插入调解案件流水
     *
     * @param medCaseTurnRecordList 案件流水
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void batchInsertCaseTurnRecord(List<MedCaseTurnRecord> medCaseTurnRecordList) {
        // 每批插入数量
        int batchInsertSize = configs.getThemisCaseConfig().getBatchInsertSize();
        // 分页
        List<List<MedCaseTurnRecord>> page = Lists.partition(medCaseTurnRecordList, batchInsertSize);
        // 分页插入
        page.forEach(item -> medCaseTurnRecordDAO.batchInsertSelective(item));
    }

    /**
     * 插入案件流水
     *
     * @param medCaseTurnRecord 案件流水
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void insertCaseTurnRecord(MedCaseTurnRecord medCaseTurnRecord) {
        medCaseTurnRecordDAO.insertSelective(medCaseTurnRecord);
    }

}