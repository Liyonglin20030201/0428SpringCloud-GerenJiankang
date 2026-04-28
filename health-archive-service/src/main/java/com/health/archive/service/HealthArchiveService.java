package com.health.archive.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.health.common.entity.HealthArchive;

public interface HealthArchiveService extends IService<HealthArchive> {

    HealthArchive getByUserId(Long userId);

    boolean createOrUpdate(HealthArchive archive, Long userId);
}
