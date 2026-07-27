package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.model.response.FieldsResponse;
import cn.fintecher.fplms.service.repository.UserFieldRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserFieldServiceTest {

    @Mock
    private UserFieldRepository userFieldRepository;

    @InjectMocks
    private UserFieldService userFieldService;

    @Test
    public void testGetFieldsWhenCalledThenReturnsCorrectFields() {
        // Arrange
        Map<String, String> field = new HashMap<>();
        field.put("id", "1");
        field.put("fieldCode", "code1");
        field.put("fieldName", "name1");
        field.put("fieldValue", "value1");
        field.put("isParent", "0");
        field.put("parentCode", "parent1");
        List<Map<String, String>> fields = Collections.singletonList(field);
        when(userFieldRepository.getFields(1L, "page1")).thenReturn(fields);

        // Act
        List<FieldsResponse> result = userFieldService.getFields(1L, "page1");

        // Assert
        assertEquals(1, result.size());
        FieldsResponse response = result.get(0);
        assertEquals(Long.valueOf(1), response.getId());
        assertEquals("code1", response.getFieldCode());
        assertEquals("name1", response.getFieldName());
        assertEquals("value1", response.getFieldValue());
        assertEquals(Integer.valueOf(0), response.getIsParent());
        assertEquals("parent1", response.getParentCode());
    }

    @Test
    public void testGetFieldsWhenNoFieldsThenReturnsEmptyList() {
        // Arrange
        when(userFieldRepository.getFields(1L, "page1")).thenReturn(Collections.emptyList());

        // Act
        List<FieldsResponse> result = userFieldService.getFields(1L, "page1");

        // Assert
        assertEquals(0, result.size());
    }

    @Test
    public void testGetFieldsWhenCalledThenReturnsCorrectData() {
        // Arrange
        Map<String, String> field = new HashMap<>();
        field.put("id", "1");
        field.put("fieldCode", "code1");
        field.put("fieldName", "name1");
        field.put("fieldValue", "value1");
        field.put("isParent", "0");
        field.put("parentCode", "parent1");
        List<Map<String, String>> fields = Collections.singletonList(field);
        when(userFieldRepository.getFields(1L, "page1")).thenReturn(fields);

        // Act
        List<FieldsResponse> result = userFieldService.getFields(1L, "page1");

        // Assert
        assertEquals(1, result.size());
        FieldsResponse response = result.get(0);
        assertEquals(Long.valueOf(1), response.getId());
        assertEquals("code1", response.getFieldCode());
        assertEquals("name1", response.getFieldName());
        assertEquals("value1", response.getFieldValue());
        assertEquals(Integer.valueOf(0), response.getIsParent());
        assertEquals("parent1", response.getParentCode());
    }

    @Test
    public void testGetFieldsWhenNoDataThenReturnsEmptyList() {
        // Arrange
        when(userFieldRepository.getFields(1L, "page1")).thenReturn(Collections.emptyList());

        // Act
        List<FieldsResponse> result = userFieldService.getFields(1L, "page1");

        // Assert
        assertEquals(0, result.size());
    }
}