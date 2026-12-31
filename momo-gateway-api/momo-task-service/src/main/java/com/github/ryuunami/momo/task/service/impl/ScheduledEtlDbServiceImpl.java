package com.github.ryuunami.momo.task.service.impl;

import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.task.entity.ScheduledEtlDb;
import com.github.ryuunami.momo.task.mapper.ScheduledEtlDbMapper;
import com.github.ryuunami.momo.task.repository.ScheduledEtlDbRepository;
import com.github.ryuunami.momo.task.repository.ScheduledEtlSqlRepository;
import com.github.ryuunami.momo.task.service.ScheduledEtlDbService;
import com.github.ryuunami.momo.task.vo.ScheduledEtlDbVo;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlDbPageSearch;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlDbSearch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 数据 ETL 用数据库服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduledEtlDbServiceImpl implements ScheduledEtlDbService {

    private final ScheduledEtlDbRepository scheduledEtlDbRepository;
    private final ScheduledEtlSqlRepository scheduledEtlSqlRepository;

    @Override
    public ScheduledEtlDbVo getScheduledEtlDbById(String id) {
        return scheduledEtlDbRepository.findById(id)
                .map(ScheduledEtlDbMapper.INSTANCE::toVO)
                .orElseThrow(() -> new CommonResourceNotFoundException("转换用数据库不存在"));
    }

    @Override
    public PagedModel<ScheduledEtlDbVo> getScheduledEtlDbPage(ScheduledEtlDbPageSearch search) {
        return scheduledEtlDbRepository.queryScheduledEtlDbPage(search);
    }

    @Override
    public List<ScheduledEtlDbVo> getScheduledEtlDbs(ScheduledEtlDbSearch search) {
        return scheduledEtlDbRepository.queryScheduledEtlDbs(search);
    }

    @Override
    public List<ScheduledEtlDbVo> getScheduledEtlDbOptions() {
        return scheduledEtlDbRepository.queryScheduledEtlDbOptions();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScheduledEtlDbVo addScheduledEtlDb(ScheduledEtlDbVo vo) {
        if (hasConnectionKey(vo) && scheduledEtlDbRepository.existsByDbIpAndDbPortAndDbName(
                vo.getDbIp(), vo.getDbPort(), vo.getDbName())) {
            throw new CommonConflictException("转换用数据库已存在");
        }

        vo.setConvertDbId(UuidUtil.get32UUID());
        ScheduledEtlDb entity = ScheduledEtlDbMapper.INSTANCE.toEntity(vo);
        ScheduledEtlDb saved = scheduledEtlDbRepository.save(entity);
        return ScheduledEtlDbMapper.INSTANCE.toVO(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveScheduledEtlDb(ScheduledEtlDbVo vo) {
        ScheduledEtlDb entity = scheduledEtlDbRepository.findById(vo.getConvertDbId())
                .orElseThrow(() -> new CommonResourceNotFoundException("转换用数据库不存在"));

        if (hasConnectionKey(vo) && scheduledEtlDbRepository.existsByDbIpAndDbPortAndDbNameAndConvertDbIdNot(
                vo.getDbIp(), vo.getDbPort(), vo.getDbName(), vo.getConvertDbId())) {
            throw new CommonConflictException("转换用数据库已存在");
        }

        ScheduledEtlDbMapper.INSTANCE.updateEntity(vo, entity);
        scheduledEtlDbRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteScheduledEtlDb(String id) {
        ScheduledEtlDb entity = scheduledEtlDbRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("转换用数据库不存在"));

        if (scheduledEtlSqlRepository.existsBySourceDbOrTargetDb(entity.getConvertDbId(), entity.getConvertDbId())) {
            throw new CommonConflictException("转换用数据库已被 ETL SQL 引用，无法删除");
        }

        scheduledEtlDbRepository.delete(entity);
    }

    private boolean hasConnectionKey(ScheduledEtlDbVo vo) {
        return StringUtils.hasText(vo.getDbIp())
                && vo.getDbPort() != null
                && StringUtils.hasText(vo.getDbName());
    }

}
