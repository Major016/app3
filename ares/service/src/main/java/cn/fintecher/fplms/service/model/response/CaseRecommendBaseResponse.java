package cn.fintecher.fplms.service.model.response;

import lombok.Data;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CaseRecommendBaseResponse
 *
 * @author: feiyang.duan
 * @date: 2022/12/7 5:22 PM
 * @description: 案件推荐api出参基类
 */
@Data
public class CaseRecommendBaseResponse<T> {
    private int code;
    private String message;
    private T data;

    public static <T> CaseRecommendBaseResponse<T> ok(T body) {
        CaseRecommendBaseResponse<T> response = new CaseRecommendBaseResponse<>();
        response.setCode(200);
        response.setMessage("成功");
        response.setData(body);
        return response;
    }

    public static <T> CaseRecommendBaseResponse<T> ok() {
        CaseRecommendBaseResponse<T> response = new CaseRecommendBaseResponse<>();
        response.setCode(200);
        response.setMessage("成功");
        return response;
    }

    public static <T> CaseRecommendBaseResponse<T> error(int code, String message) {
        CaseRecommendBaseResponse<T> response = new CaseRecommendBaseResponse<>();
        response.setCode(code);
        response.setMessage(message);
        return response;
    }

}
