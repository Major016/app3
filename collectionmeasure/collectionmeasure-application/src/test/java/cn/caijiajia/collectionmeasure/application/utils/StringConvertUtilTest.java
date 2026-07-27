package cn.caijiajia.collectionmeasure.application.utils;

import cn.caijiajia.collectionmeasure.domain.enums.IndexSourceEnum;
import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StringConvertUtilTest extends TestCase {

    public void testEscapeLike_() {
    }

    public void testEscapeAllLike_() {
    }

    public void testEscapeLikeSelfStr() {
    }

    public void testStr2List() {
    }

    public void testExp2AppearStr() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assert "'A'+'B'*'C'".equals(StringConvertUtil.expCodeNameConvert("'a'+'b'*'c'", map));
    }

    public void testGenerateIndexCodeWithValidSource() {
        // Arrange (准备阶段)
        String validSource = IndexSourceEnum.JX_BASE.getCode();

        // Act (执行阶段)
        List<String> result = StringConvertUtil.generateIndexCode(validSource);

        // Assert (断言阶段)
        assertNotNull(result);
        assertTrue(result.size() >= 3 && result.size() <= 15);
    }

    public void testGenerateIndexCodeWithInvalidSource() {
        // Arrange (准备阶段)
        String invalidSource = "INVALID_SOURCE";

        // Act (执行阶段)
        List<String> result = StringConvertUtil.generateIndexCode(invalidSource);

        // Assert (断言阶段)
        assertTrue(result == null);
    }

    public void testGenerateBatchIndexCodeWithInvalidSource() {
        // Arrange (准备阶段)
        String invalidSource = IndexSourceEnum.SYSTEM.getCode();

        // Act (执行阶段)
        // 循环1000次，是否有重复
        List<String> list = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            list.addAll(StringConvertUtil.generateIndexCode(invalidSource));
        }
        System.out.println(list.size());
        System.out.println(StringConvertUtil.list2Str(list, ","));
        System.out.println(list.stream().distinct().count());
        System.out.println(StringConvertUtil.list2Str(list.stream().distinct().collect(Collectors.toList()), ","));
        System.out.println(list.size() == list.stream().distinct().count());
        // Assert (断言阶段)
        assertTrue(list.size() - list.stream().distinct().count() < 5);
    }
}