package cn.caijiajia.collection.service.avaya.parser;

import cn.caijiajia.collection.domain.AvayaReportCallResult;
import cn.caijiajia.collection.mapper.AvayaReportCallResultMapper;
import com.csvreader.CsvReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Created by xuhualong on 2017/1/9.
 */
@Component
public class ReportCallResultParser extends BaseParser {
    @Autowired
    private AvayaReportCallResultMapper avayaReportCallResultMapper;

    /**
     * 解析抽象方法
     *
     * @param csvReader
     * @param date
     * @throws Exception
     */
    @Override
    protected void parse(CsvReader csvReader, Date date, String sourceId) throws Exception {
        AvayaReportCallResult record = new AvayaReportCallResult();
        while (csvReader.readRecord()) {
            setAllFieldValue(record, csvReader);
            record.setDataTime(date);
            record.setSourceId(sourceId);
            avayaReportCallResultMapper.insertSelective(record);
        }
    }

    @Override
    protected String getParserName() {
        return "reportCallResult";
    }
}
