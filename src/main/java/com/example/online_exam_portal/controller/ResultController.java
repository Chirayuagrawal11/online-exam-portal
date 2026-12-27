package com.example.online_exam_portal.controller;
import com.example.online_exam_portal.entity.Result;
import com.example.online_exam_portal.service.ResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/results")
public class ResultController {
    @Autowired
    private ResultService service;

    @PostMapping
    public Result saveResult(@RequestBody Result result) {
        return service.saveResult(result);
    }

    @GetMapping
    public List<Result> getAllResults() {
        return service.getAllResults();
    }

    @GetMapping("/{id}")
    public Result getResultById(@PathVariable Long id) {
        return service.getResultById(id);
    }

    @DeleteMapping("/{id}")
    public String deleteResult(@PathVariable Long id) {
        service.deleteResult(id);
        return "Result Deleted Successfully";
    }
}
