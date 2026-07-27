package cn.caijiajia.collectionmeasure.dto.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.alibaba.excel.enums.BooleanEnum;
import lombok.*;

/**
 * 测试结果下载VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ColumnWidth(18)
@HeadStyle(fillForegroundColor = 53)
@HeadFontStyle(fontHeightInPoints = 10, bold = BooleanEnum.FALSE)
public class TrialResultDownloadVo {

    @ExcelProperty("序号")
    private Integer id;

    @ExcelProperty("用户名")
    private String userName;

    @ExcelProperty("徽章代码")
    private String badgeKey;

    @ExcelProperty("徽章名称")
    private String badgeName;

    @ExcelProperty("徽章达成时间")
    private String achievedAt; // yyyy-MM-dd HH:mm:ss

    @ExcelProperty("方案值")
    private String planResult;
}