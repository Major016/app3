package cn.caijiajia.collectionmeasure.application.service.measure.write;

import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureWriterInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureWriterOutput;
import lombok.extern.slf4j.Slf4j;

/**
 * 写入抽象
 *
 * @author shijianpeng
 */
@Slf4j
public abstract class AbstractWriter {

    /**
     * 是否支持
     *
     * @param writerInput writerInput
     * @return boolean true 是 false 否
     */
    public abstract boolean isSupport(MeasureWriterInput writerInput);

    /**
     * 写入指标计算结果
     *
     * @param writerInput writerInput
     * @return MeasureWriterOutput output
     */
    public abstract MeasureWriterOutput write(MeasureWriterInput writerInput);

}
