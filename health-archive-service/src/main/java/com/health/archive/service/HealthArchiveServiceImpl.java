package com.health.archive.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.archive.mapper.HealthArchiveMapper;
import com.health.common.constant.CommonConstants;
import com.health.common.entity.HealthArchive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthArchiveServiceImpl extends ServiceImpl<HealthArchiveMapper, HealthArchive> implements HealthArchiveService {

    private final HealthArchiveMapper healthArchiveMapper;

    @Override
    public HealthArchive getByUserId(Long userId) {
        return healthArchiveMapper.selectOne(
                new LambdaQueryWrapper<HealthArchive>()
                        .eq(HealthArchive::getUserId, userId)
                        .eq(HealthArchive::getDeleted, CommonConstants.NOT_DELETED)
        );
    }

    @Override
    public boolean createOrUpdate(HealthArchive archive, Long userId) {
        HealthArchive existArchive = getByUserId(userId);
        
        if (existArchive == null) {
            archive.setUserId(userId);
            archive.setDeleted(CommonConstants.NOT_DELETED);
            return save(archive);
        } else {
            archive.setId(existArchive.getId());
            return updateById(archive);
        }
    }
}
