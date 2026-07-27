package cn.caijiajia.aresplus.application.service.personmgm.revertJson;

import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;

import java.text.SimpleDateFormat;

public interface RevertJsonConfigValue {

    static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    public PersonSchedulingExcelModel revertJson(String json);
}
