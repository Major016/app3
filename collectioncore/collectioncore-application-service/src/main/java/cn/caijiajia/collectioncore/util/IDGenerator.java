package cn.caijiajia.collectioncore.util;

import cn.caijiajia.sequence.client.SequenceClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * ClassName: IDGenerator <br/>
 * Function: ID生成器<br/>
 * date: 2025年10月27日 19:38 <br/>
 *
 * @author sukailiang
 * @since JDK 1.8
 */
@Slf4j
@Component
public class IDGenerator {

    private final static String CASE_SEQ_NAME = "CASE_ID";

    @Autowired
    private SequenceClient sequenceClient;

    /**
     * generateCaseIds: 批量生成ID序列号
     * 
     * @param count 批量生成数量
     * @return List<String>
     */
    // 生成指定数量的用例ID
    public List<String> generateCaseIds(int count) {
        List<String> ids = new ArrayList<>(count);
        // 8-4-4-4-12
        String prefix = DateFormatUtils.format(System.currentTimeMillis(), "yyyyMMdd-HHmm-ss00-SSS0-");
        // 从分布式序列客户端获取批次序列号
        for (int i = 0; i < count; i++) {
            long seqNo = (long)sequenceClient.getBatchSeqNum(CASE_SEQ_NAME).get("value") + 1;
            ids.add(prefix + StringUtils.leftPad(String.valueOf(seqNo), 12, '0'));
        }
        return ids;
    }
}
