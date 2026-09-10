package com.github.ryuunami.momo.gateway.utils;

import org.springframework.core.convert.converter.Converter;
import org.springframework.util.StringUtils;

/**
 * <TODO description class purpose>
 *
 * @author ryuunami
 */
public class CustomKeyValueConverter implements Converter<String, CustomKeyValue> {
    private static final String INVALID_CONFIGURATION_MESSAGE = "Invalid configuration, expected format is: 'key:value'";

    @Override
    public CustomKeyValue convert(String source) throws IllegalArgumentException {
        try {
            if (source.contains(":")) {
                int index;
                if(source.contains("http")){
                    index = source.indexOf(":");
                }else{
                    index = source.lastIndexOf(":");
                }

                String key = source.substring(0, index);
                String value = source.substring(index + 1);
                if (StringUtils.hasText(key) && StringUtils.hasText(value)) {
                    return new CustomKeyValue(key, value);
                }
            }
            throw new IllegalArgumentException(INVALID_CONFIGURATION_MESSAGE);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new IllegalArgumentException(INVALID_CONFIGURATION_MESSAGE);
        }
    }
}
