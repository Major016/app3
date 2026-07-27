package cn.caijiajia.collection.service.avaya.parser;

import cn.caijiajia.collection.domain.AvayaOriginalManualDial;
import cn.caijiajia.collection.mapper.AvayaOriginalManualDialMapper;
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
public class OriginalManualDialParser extends BaseParser {
    @Autowired
    private AvayaOriginalManualDialMapper avayaOriginalManualDialMapper;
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
        AvayaOriginalManualDial record = new AvayaOriginalManualDial();
        while (csvReader.readRecord()) {
            setAllFieldValue(record, csvReader);
            record.setDataTime(date);
            record.setSourceId(sourceId);

            if(!StringUtils.isNotEmpty(record.getFilePath())&&"null".equals(record.getFilePath())){

                recordService.storeRecord(record.getCallId(),record.getCalled(),record.getDevice(),record.getFilePath(),null);

            }

            avayaOriginalManualDialMapper.insertSelective(record);
        }
    }

    @Override
    protected String getParserName() {
        return "originalManualDial";
    }
}
