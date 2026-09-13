package com.github.ryuunami.momo.gateway.service.impl;

import com.github.ryuunami.momo.gateway.repository.CodeConvertTypeRepository;
import com.github.ryuunami.momo.gateway.repository.CodeFilterTypeRepository;
import com.github.ryuunami.momo.gateway.repository.CodeProcessMethodRepository;
import com.github.ryuunami.momo.gateway.service.ConfCodeService;
import com.github.ryuunami.momo.gateway.utils.CodeType;
import com.github.ryuunami.momo.gateway.vo.ConfCodeVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfCodeServiceImpl implements ConfCodeService {

    private final CodeConvertTypeRepository codeConvertTypeRepository;
    private final CodeFilterTypeRepository codeFilterTypeRepository;
    private final CodeProcessMethodRepository codeProcessMethodRepository;

    @Override
    public Mono<List<ConfCodeVo>> getCodeData(String codeType) {
        CodeType codeValue = CodeType.fromValue(codeType);
        return switch (codeValue) {
            case FILTER_TYPE -> getFilterType();
            case CONVERT_TYPE -> getConvertType();
            case PROCESS_METHOD -> getProcessMethod();
        };

    }


    private Mono<List<ConfCodeVo>> getFilterType() {
        return codeFilterTypeRepository.findAll()
                .filter(item -> "1".equals(item.getEnable()))
                .map(item -> ConfCodeVo.builder()
                        .value(item.getFilterTypeCode())
                        .label(item.getFilterTypeName())
                        .build()).collectList();
    }

    private Mono<List<ConfCodeVo>> getConvertType() {
        return codeConvertTypeRepository.findAll()
                .filter(item -> "1".equals(item.getEnable()))
                .map(item -> ConfCodeVo.builder()
                        .value(item.getConvertTypeCode())
                        .label(item.getConvertTypeName())
                        .build()).collectList();
    }

    private Mono<List<ConfCodeVo>> getProcessMethod() {
        return codeProcessMethodRepository.findAll()
                .filter(item -> "1".equals(item.getEnable()))
                .map(item -> ConfCodeVo.builder()
                        .value(item.getProcessMethodCode())
                        .label(item.getProcessMethodName())
                        .build()).collectList();
    }
}
