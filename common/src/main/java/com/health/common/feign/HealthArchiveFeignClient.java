package com.health.common.feign;

import com.health.common.entity.HealthArchive;
import com.health.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "health-archive-service", path = "/archive")
public interface HealthArchiveFeignClient {

    @GetMapping("/user/{userId}")
    Result<HealthArchive> getArchiveByUserId(@PathVariable("userId") Long userId);
}
