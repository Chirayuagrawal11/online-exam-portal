package com.example.online_exam_portal.service;
import com.example.online_exam_portal.entity.Result;
import com.example.online_exam_portal.reposirty.ResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResultService {
    @Autowired
    private ResultRepository repository;

    public Result saveResult(Result result) {
        return repository.save(result);
    }

    public List<Result> getAllResults() {
        return repository.findAll();
    }

    public Result getResultById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void deleteResult(Long id) {
        repository.deleteById(id);
    }
}
