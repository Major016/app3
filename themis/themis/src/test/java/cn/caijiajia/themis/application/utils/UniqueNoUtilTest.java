package cn.caijiajia.themis.application.utils;

import org.junit.jupiter.api.Test;
import org.junit.platform.commons.util.StringUtils;

/**
 * The type Unique no util test.
 */
class UniqueNoUtilTest {

    /**
     * Gets today batch no.
     */
    @Test
    void getTodayBatchNo() {
        assert StringUtils.isNotBlank(UniqueNoUtil.getTodayBatchNo());
    }

    /**
     * Gets ds by batch no.
     */
    @Test
    void getDsByBatchNo() {
        assert StringUtils.isNotBlank(UniqueNoUtil.getDsByBatchNo(UniqueNoUtil.getTodayBatchNo()));
    }

    /**
     * Gets ds date by batch no.
     */
    @Test
    void getDsDateByBatchNo() {
        assert null != UniqueNoUtil.getDsDateByBatchNo(UniqueNoUtil.getTodayBatchNo());
    }

}