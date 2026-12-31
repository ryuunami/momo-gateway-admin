package com.github.ryuunami.momo.task.service.impl;

import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.task.entity.ScheduledEtlSql;
import com.github.ryuunami.momo.task.mapper.ScheduledEtlSqlMapper;
import com.github.ryuunami.momo.task.repository.ScheduledEtlDbRepository;
import com.github.ryuunami.momo.task.repository.ScheduledEtlSqlRepository;
import com.github.ryuunami.momo.task.service.ScheduledEtlSqlService;
import com.github.ryuunami.momo.task.vo.ScheduledEtlSqlVo;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlSqlPageSearch;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlSqlSearch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 数据 ETL 用 SQL 服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduledEtlSqlServiceImpl implements ScheduledEtlSqlService {

    private final ScheduledEtlSqlRepository scheduledEtlSqlRepository;
    private final ScheduledEtlDbRepository scheduledEtlDbRepository;

    @Override
    public ScheduledEtlSqlVo getScheduledEtlSqlById(String id) {
        return scheduledEtlSqlRepository.findById(id)
                .map(ScheduledEtlSqlMapper.INSTANCE::toVO)
                .orElseThrow(() -> new CommonResourceNotFoundException("转换 SQL 不存在"));
    }

    @Override
    public PagedModel<ScheduledEtlSqlVo> getScheduledEtlSqlPage(ScheduledEtlSqlPageSearch search) {
        return scheduledEtlSqlRepository.queryScheduledEtlSqlPage(search);
    }

    @Override
    public List<ScheduledEtlSqlVo> getScheduledEtlSqls(ScheduledEtlSqlSearch search) {
        return scheduledEtlSqlRepository.queryScheduledEtlSqls(search);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScheduledEtlSqlVo addScheduledEtlSql(ScheduledEtlSqlVo vo) {
        if (scheduledEtlSqlRepository.existsByConvertSqlName(vo.getConvertSqlName())) {
            throw new CommonConflictException("转换 SQL 名称已存在");
        }
        validateDatabaseExists(vo.getSourceDb(), "源数据库不存在");
        validateDatabaseExists(vo.getTargetDb(), "目标数据库不存在");

        vo.setConvertSqlId(UuidUtil.get32UUID());
        ScheduledEtlSql entity = ScheduledEtlSqlMapper.INSTANCE.toEntity(vo);
        ScheduledEtlSql saved = scheduledEtlSqlRepository.save(entity);
        return ScheduledEtlSqlMapper.INSTANCE.toVO(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveScheduledEtlSql(ScheduledEtlSqlVo vo) {
        ScheduledEtlSql entity = scheduledEtlSqlRepository.findById(vo.getConvertSqlId())
                .orElseThrow(() -> new CommonResourceNotFoundException("转换 SQL 不存在"));

        if (StringUtils.hasText(vo.getConvertSqlName())
                && scheduledEtlSqlRepository.existsByConvertSqlNameAndConvertSqlIdNot(
                        vo.getConvertSqlName(), vo.getConvertSqlId())) {
            throw new CommonConflictException("转换 SQL 名称已存在");
        }
        validateDatabaseExists(vo.getSourceDb(), "源数据库不存在");
        validateDatabaseExists(vo.getTargetDb(), "目标数据库不存在");

        ScheduledEtlSqlMapper.INSTANCE.updateEntity(vo, entity);
        scheduledEtlSqlRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteScheduledEtlSql(String id) {
        ScheduledEtlSql entity = scheduledEtlSqlRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("转换 SQL 不存在"));

        scheduledEtlSqlRepository.delete(entity);
    }

    private void validateDatabaseExists(String dbId, String message) {
        if (StringUtils.hasText(dbId) && !scheduledEtlDbRepository.existsById(dbId)) {
            throw new CommonResourceNotFoundException(message);
        }
    }

}
