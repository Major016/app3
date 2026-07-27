package cn.caijiajia.collection.service.avaya.parser;

import cn.caijiajia.collection.domain.AvayaOriginalAutoDial;
import cn.caijiajia.collection.mapper.AvayaOriginalAutoDialMapper;
import cn.caijiajia.collection.service.avaya.RecordService;
import com.csvreader.CsvReader;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Created by xuhualong on 2017/1/9.
 */
@Component
public class OriginalAutoDiallParser extends BaseParser {
    @Autowired
    private AvayaOriginalAutoDialMapper avayaOriginalAutoDialMapper;

    @Autowired
    private RecordService recordService;

    /**
     * 解析抽象方法
     *
     * @param csvReader
     * @param date
     * @throws Exception
     */
    @Override
    protected void parse(CsvReader csvReader, Date date, String sourceId) throws Exception {
        AvayaOriginalAutoDial record = new AvayaOriginalAutoDial();
        while (csvReader.readRecord()) {
            setAllFieldValue(record, csvReader);
            record.setDataTime(date);
            record.setSourceId(sourceId);
            avayaOriginalAutoDialMapper.insertSelective(record);


            if(!StringUtils.isNotEmpty(record.getRecordFile())&&"null".equals(record.getRecordFile())){

                recordService.storeRecord(record.getCallId(),record.getPhone(),record.getDevice(),record.getRecordFile(),null);

            }
        }
    }

    @Override
    protected String getParserName() {
        return "originalAutoDial";
    }
}
