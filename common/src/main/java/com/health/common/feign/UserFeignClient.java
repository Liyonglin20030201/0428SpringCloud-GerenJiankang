package com.health.common.feign;

import com.health.common.entity.User;
import com.health.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "auth-service", path = "/user")
public interface UserFeignClient {

    @GetMapping("/info/{id}")
    Result<User> getUserById(@PathVariable("id") Long id);

    @GetMapping("/info/username")
    Result<User> getUserByUsername(@RequestParam("username") String username);

    @GetMapping("/current")
    Result<User> getCurrentUser();
}
