package com.vti.testing_system.controller;

import com.vti.testing_system.entity.Position;
import com.vti.testing_system.service.IPositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("api/v1/positions")
public class PositionController {

    @Autowired
    private IPositionService positionService;

    @GetMapping
    public List<Position> findAll() {
        return positionService.findAll();
    }
}
