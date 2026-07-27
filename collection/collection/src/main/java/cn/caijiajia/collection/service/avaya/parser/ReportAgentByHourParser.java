package cn.caijiajia.collection.service.avaya.parser;

import cn.caijiajia.collection.domain.AvayaReportAgentByhour;
import cn.caijiajia.collection.mapper.AvayaReportAgentByhourMapper;
import com.csvreader.CsvReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Created by xuhualong on 2017/1/9.
 */
@Component
public class ReportAgentByHourParser extends BaseParser {
    @Autowired
    private AvayaReportAgentByhourMapper avayaReportAgentByhourMapper;

    /**
     * 解析抽象方法
     *
     * @param csvReader
     * @param date
     * @throws Exception
     */
    @Override
    protected void parse(CsvReader csvReader, Date date, String sourceId) throws Exception {
        AvayaReportAgentByhour record = new AvayaReportAgentByhour();
        while (csvReader.readRecord()) {
            setAllFieldValue(record, csvReader);
            record.setDataTime(date);
            record.setSourceId(sourceId);
            avayaReportAgentByhourMapper.insertSelective(record);
        }
    }

    @Override
    protected String getParserName() {
        return "agentByHour";
    }
}
