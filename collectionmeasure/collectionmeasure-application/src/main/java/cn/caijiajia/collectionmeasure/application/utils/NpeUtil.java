package cn.caijiajia.collectionmeasure.application.utils;

import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureProcessorInput;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureReaderInput;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureWriterInput;

/**
 * @author shijianpeng
 */
public class NpeUtil {

    /**
     * 获取任务Id
     *
     * @param readerInput input
     * @return String
     */
    public static String getTaskId(MeasureReaderInput readerInput) {
        if (readerInput == null) {
            return null;
        }
        return getTaskId(readerInput.getMeasureTask());
    }

    /**
     * 获取任务Id
     *
     * @param writerInput input
     * @return String
     */
    public static String getTaskId(MeasureWriterInput writerInput) {
        if (writerInput == null) {
            return null;
        }
        return getTaskId(writerInput.getMeasureTask());
    }

    /**
     * 获取任务Id
     *
     * @param processorInput input
     * @return String
     */
    public static String getTaskId(MeasureProcessorInput processorInput) {
        if (processorInput == null) {
            return null;
        }
        return getTaskId(processorInput.getMeasureTask());
    }

    /**
     * 获取任务Id
     *
     * @param measureTask input
     * @return String
     */
    public static String getTaskId(MeasureTask measureTask) {
        if (measureTask == null) {
            return null;
        }
        return measureTask.getTaskId();
    }

}
