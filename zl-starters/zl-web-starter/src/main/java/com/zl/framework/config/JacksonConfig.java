package com.zl.framework.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

/**
 * Jackson 全局配置：统一时间格式、时区、null 策略、未知字段策略与 Long 精度序列化
 *
 * 设计要点：
 * 1. LocalDateTime / LocalDate / LocalTime 统一输出格式，禁用时间戳数组；
 * 2. 时区固定 Asia/Shanghai；
 * 3. null 字段不参与序列化（NON_NULL），统一响应更简洁；
 * 4. 反序列化忽略未知字段（避免下游契约演进导致的解析失败）；
 * 5. Long 转字符串，防止前端 JS 超出 2^53 精度丢失（仅作用于 JSON 序列化，不影响 Java 内部）。
 *
 * @Author GuihaoLv
 */
@AutoConfiguration
public class JacksonConfig {

    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final String TIME_PATTERN = "HH:mm:ss";
    private static final String DEFAULT_TIME_ZONE = "Asia/Shanghai";

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        return builder -> builder
                .timeZone(TimeZone.getTimeZone(DEFAULT_TIME_ZONE))
                // null 值不序列化，统一响应契约
                .serializationInclusion(JsonInclude.Include.NON_NULL)
                // 反序列化忽略未知字段，增强向前兼容性
                .featuresToDisable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                // 禁用将时间序列化为时间戳数组，统一使用格式化字符串
                .serializers(
                        new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATE_TIME_PATTERN)),
                        new LocalDateSerializer(DateTimeFormatter.ofPattern(DATE_PATTERN)),
                        new LocalTimeSerializer(DateTimeFormatter.ofPattern(TIME_PATTERN)))
                .deserializers(
                        new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(DATE_TIME_PATTERN)),
                        new LocalDateDeserializer(DateTimeFormatter.ofPattern(DATE_PATTERN)),
                        new LocalTimeDeserializer(DateTimeFormatter.ofPattern(TIME_PATTERN)))
                // Long 转字符串，避免前端精度丢失
                .serializerByType(Long.class, ToStringSerializer.instance)
                .serializerByType(Long.TYPE, ToStringSerializer.instance);
    }
}