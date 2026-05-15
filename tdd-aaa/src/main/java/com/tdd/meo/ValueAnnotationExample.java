package com.tdd.meo;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Use the @Value annotation to get configuration example.
 *
 * @author lixiaoshuang
 */
@RestController
@RequestMapping("/aaa")
@RefreshScope
public class ValueAnnotationExample {

    @Value("${aaa:}")
    private String prefix;

    @GetMapping("/hello")
    public Map<String, String> getConfigInfo() {
        Map<String, String> result = new HashMap<>(4);
        result.put("prefix", prefix);
        return result;
    }
}
