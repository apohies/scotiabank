package com.scotiabank.students.config;

import com.scotiabank.students.models.enums.Status;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions;
import org.springframework.data.r2dbc.dialect.H2Dialect;

import java.util.List;

@Configuration
public class R2dbcConfig {

    @Bean
    public R2dbcCustomConversions r2dbcCustomConversions() {
        return R2dbcCustomConversions.of(
                H2Dialect.INSTANCE,
                List.of(new StatusWritingConverter(), new StatusReadingConverter())
        );
    }

    @WritingConverter
    public static class StatusWritingConverter implements Converter<Status, String> {
        @Override
        public String convert(Status status) {
            return status.name();
        }
    }

    @ReadingConverter
    public static class StatusReadingConverter implements Converter<String, Status> {
        @Override
        public Status convert(String value) {
            return Status.valueOf(value);
        }
    }
}