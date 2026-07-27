package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.model.response.FieldsResponse;
import cn.fintecher.fplms.service.repository.UserFieldRepository;
import com.alibaba.fastjson.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserFieldService {

    @Autowired
    private UserFieldRepository userFieldRepository;

    public List<FieldsResponse> getFields(Long userId, String page) {
        List<Map<String, String>> fields = userFieldRepository.getFields(userId, page);
        JSONArray jsonArray = new JSONArray();
        jsonArray.addAll(fields);
        List<FieldsResponse> list = jsonArray.toJavaList(FieldsResponse.class);
        return list;
    }
}
