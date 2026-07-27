package cn.caijiajia.collection.service.avaya.parser;

import cn.caijiajia.collection.domain.AvayaResultFile;
import cn.caijiajia.collection.mapper.AvayaResultFileMapper;
import com.csvreader.CsvReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Created by xuhualong on 2017/1/9.
 */
@Component
public class ResultFileParser extends BaseParser {
    @Autowired
    private AvayaResultFileMapper avayaResultFileMapper;

    /**
     * 解析抽象方法
     *
     * @param csvReader
     * @param date
     * @throws Exception
     */
    @Override
    protected void parse(CsvReader csvReader, Date date, String sourceId) throws Exception {
        AvayaResultFile record = new AvayaResultFile();
        while (csvReader.readRecord()) {
            setAllFieldValue(record, csvReader);
            record.setDataTime(date);
            record.setSourceId(sourceId);
            avayaResultFileMapper.insertSelective(record);
        }
    }

    @Override
    protected String getParserName() {
        return "resultFile";
    }
}
