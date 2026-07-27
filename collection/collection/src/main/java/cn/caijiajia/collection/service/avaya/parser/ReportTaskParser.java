package cn.caijiajia.collection.service.avaya.parser;

import cn.caijiajia.collection.domain.AvayaReportTask;
import cn.caijiajia.collection.mapper.AvayaReportTaskMapper;
import com.csvreader.CsvReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Created by xuhualong on 2017/1/4.
 */
@Component
public class ReportTaskParser extends BaseParser {
    @Autowired
    private AvayaReportTaskMapper avayaReportTaskMapper;

    @Override
    protected void parse(CsvReader csvReader, Date date, String sourceId) throws Exception {
        AvayaReportTask record = new AvayaReportTask();
        while (csvReader.readRecord()) {
            setAllFieldValue(record, csvReader);
            record.setDataTime(date);
            record.setSourceId(sourceId);
            avayaReportTaskMapper.insertSelective(record);
        }
    }

    @Override
    protected String getParserName() {
        return "reportTask";
    }
}
