package com.health.common.feign;

import com.health.common.entity.VitalSigns;
import com.health.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "vital-signs-service", path = "/vitals")
public interface VitalSignsFeignClient {

    @GetMapping("/latest/{userId}")
    Result<VitalSigns> getLatestByUserId(@PathVariable("userId") Long userId);

    @GetMapping("/list/{userId}")
    Result<List<VitalSigns>> getByUserId(@PathVariable("userId") Long userId,
                                           @RequestParam(value = "startDate", required = false) String startDate,
                                           @RequestParam(value = "endDate", required = false) String endDate,
                                           @RequestParam(value = "limit", required = false, defaultValue = "30") Integer limit);
}
