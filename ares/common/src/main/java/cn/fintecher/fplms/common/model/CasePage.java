package cn.fintecher.fplms.common.model;

import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

/**
 *  @author: qijigui
 * @Date: 2018-11-05 10:18
 * @Description: 重写的Page
 */
public class CasePage<T> extends PageImpl<T> {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("其他数据")
    private List<OtherDataModel> otherData;

    public CasePage(List<T> content, Pageable pageable, long total) {
        super(content, pageable, total);
        this.otherData = new ArrayList<>();
    }

    public CasePage<T> putOtherData(String label, Object value) {
        this.otherData.add(new OtherDataModel(label, value));
        return this;
    }

    public List<OtherDataModel> getOtherData() {
        return otherData;
    }

    private class OtherDataModel {

        private String label;

        private Object value;

        private OtherDataModel(String label, Object value) {
            this.label = label;
            this.value = value;
        }

        public String getLabel() {
            return label;
        }

        public Object getValue() {
            return value;
        }
    }
}
