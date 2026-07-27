package cn.caijiajia.collection.service.avaya.parser;

import cn.caijiajia.collection.domain.AvayaReportCheckInOut;
import cn.caijiajia.collection.mapper.AvayaReportCheckInOutMapper;
import com.csvreader.CsvReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Created by xuhualong on 2017/1/9.
 */
@Component
public class ReportLoginParser extends  BaseParser {
    @Autowired
   private AvayaReportCheckInOutMapper avayaReportCheckInOutMapper;
    /**
     * 解析抽象方法
     *
     * @param csvReader
     * @param date
     * @throws Exception
     */
    @Override
    protected void parse(CsvReader csvReader, Date date, String sourceId) throws Exception {
        AvayaReportCheckInOut record = new AvayaReportCheckInOut();
        while (csvReader.readRecord()) {
            setAllFieldValue(record, csvReader);
            record.setDataTime(date);
            record.setSourceId(sourceId);
            avayaReportCheckInOutMapper.insertSelective(record);
        }
    }

    @Override
    protected String getParserName() {
        return "reportLogin";
    }
}
