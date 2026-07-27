package cn.caijiajia.themis.application.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.TimeZone;

/**
 * JsonUtil
 *
 * @author shijianpeng
 */
@Slf4j
public class JsonUtil {
    /**
     * writeValueAsString
     *
     * @param obj obj
     * @return String
     */
    public static String writeValueAsString(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return SingletonHolder.OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.warn("toJson error,obj:{}", obj, e);
        }
        return null;
    }

    /**
     * readValue
     *
     * @param str       str
     * @param valueType valueType
     * @param <T>       <T>
     * @return T
     */
    public static <T> T readValue(String str, Class<T> valueType) {
        if (StringUtils.isBlank(str)) {
            return null;
        }
        try {
            return SingletonHolder.OBJECT_MAPPER.readValue(str, valueType);
        } catch (Exception e) {
            log.warn("readValue error,str:{},valueType:{}", str, valueType, e);
        }
        return null;
    }

    /**
     * readValue
     *
     * @param str          str
     * @param valueTypeRef valueTypeRef
     * @param <T>          <T>
     * @return T
     */
    public static <T> T readValue(String str, TypeReference<T> valueTypeRef) {
        if (StringUtils.isBlank(str)) {
            return null;
        }
        try {
            return SingletonHolder.OBJECT_MAPPER.readValue(str, valueTypeRef);
        } catch (Exception e) {
            log.warn("readValue error,str:{},valueTypeRef:{}", str, valueTypeRef, e);
        }
        return null;
    }

    /**
     * readValue
     *
     * @param str       str
     * @param valueType valueType
     * @param <T>       <T>
     * @return T
     */
    public static <T> T readValue(String str, JavaType valueType) {
        if (StringUtils.isBlank(str)) {
            return null;
        }
        try {
            return SingletonHolder.OBJECT_MAPPER.readValue(str, valueType);
        } catch (Exception e) {
            log.warn("readValue error,str:{},valueType:{}", str, valueType, e);
        }
        return null;
    }

    /**
     * convertValue
     *
     * @param fromValue fromValue
     * @param valueType valueType
     * @param <T>       <T>
     * @return T
     */
    public static <T> T convertValue(Object fromValue, Class<T> valueType) {
        if (fromValue == null) {
            return null;
        }
        return SingletonHolder.OBJECT_MAPPER.convertValue(fromValue, valueType);
    }

    /**
     * convertValue
     *
     * @param fromValue      fromValue
     * @param toValueTypeRef toValueTypeRef
     * @param <T>            <T>
     * @return T
     */
    public static <T> T convertValue(Object fromValue, TypeReference<T> toValueTypeRef) {
        if (fromValue == null) {
            return null;
        }
        return SingletonHolder.OBJECT_MAPPER.convertValue(fromValue, toValueTypeRef);
    }

    /**
     * convertValue
     *
     * @param fromValue   fromValue
     * @param toValueType toValueType
     * @param <T>         <T>
     * @return T
     */
    public static <T> T convertValue(Object fromValue, JavaType toValueType) {
        if (fromValue == null) {
            return null;
        }
        return SingletonHolder.OBJECT_MAPPER.convertValue(fromValue, toValueType);
    }

    private static class SingletonHolder {
        private static final ObjectMapper OBJECT_MAPPER;

        static {
            OBJECT_MAPPER = new ObjectMapper();
            OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            OBJECT_MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            OBJECT_MAPPER.setTimeZone(TimeZone.getDefault());
        }
    }

    /**
     * Timestamp Deserializer
     */
    public static class CustomTimestampDeserializer extends JsonDeserializer<Date> {
        @Override
        public Date deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
            String dateStr = jsonParser.getText();
            return NewDateUtil.localDateTime2Date(LocalDateTime.parse(dateStr, NewDateUtil.UUUU_MM_DD_HH_MM_SS_SS_FORMATTER_STRICT));
        }
    }

    /**
     * Timestamp Serializer
     */
    public static class CustomTimestampSerializer extends JsonSerializer<Date> {
        @Override
        public void serialize(Date value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            String str = NewDateUtil.UUUU_MM_DD_HH_MM_SS_SS_FORMATTER_STRICT.format(NewDateUtil.date2LocalDateTime(value));
            gen.writeString(str);
        }
    }
}
