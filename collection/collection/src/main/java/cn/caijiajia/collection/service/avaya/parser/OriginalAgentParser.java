package cn.caijiajia.collection.service.avaya.parser;

import cn.caijiajia.collection.domain.AvayaOriginalAgent;
import cn.caijiajia.collection.mapper.AvayaOriginalAgentMapper;
import com.csvreader.CsvReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Created by xuhualong on 2017/1/9.
 */
@Component
public class OriginalAgentParser extends BaseParser {
    @Autowired
    private AvayaOriginalAgentMapper avayaOriginalAgentMapper;

    /**
     * 解析抽象方法
     *
     * @param csvReader
     * @param date
     * @throws Exception
     */
    @Override
    protected void parse(CsvReader csvReader, Date date, String sourceId) throws Exception {
        AvayaOriginalAgent record = new AvayaOriginalAgent();
        while (csvReader.readRecord()) {
            setAllFieldValue(record, csvReader);
            record.setDataTime(date);
            record.setSourceId(sourceId);
            avayaOriginalAgentMapper.insertSelective(record);
        }
    }

    @Override
    protected String getParserName() {
        return "originalAgent";
    }
}
