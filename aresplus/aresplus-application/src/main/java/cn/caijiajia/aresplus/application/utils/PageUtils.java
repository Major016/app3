package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.aresplus.domain.vo.caseinfo.AbstractMutiCaseInfoQueryVo;

public class PageUtils {

    /**
     * 自定义分页操作
     * @param page 前端传递来的第几页
     * @param size 前端传递来的页大小
     * @param caseInfoQueryVo
     */
    public static void pageDivision(int page, int size, AbstractMutiCaseInfoQueryVo caseInfoQueryVo) {
        /**
         当前 index = 页数 * 页大小, 从0开始计算
         全部案件池不传递 index, index 忽略
         startIndex = page * pageSize + index - 1 = page * pageSize
         endIndex = (page + 1) * pageSize + index -1 = page * pageSize + page
         */
        long start = (long) page * size;
        long end = size;

        caseInfoQueryVo.setStartIndex(start);
        caseInfoQueryVo.setEndIndex(end);
    }
}
