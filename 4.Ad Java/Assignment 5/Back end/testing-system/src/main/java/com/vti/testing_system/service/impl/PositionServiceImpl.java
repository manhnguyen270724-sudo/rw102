package com.vti.testing_system.service.impl;

import com.vti.testing_system.entity.Position;
import com.vti.testing_system.repository.IPositionRepository;
import com.vti.testing_system.service.IPositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PositionServiceImpl implements IPositionService {

    @Autowired
    private IPositionRepository positionRepository;

    @Override
    public List<Position> findAll() {
        return positionRepository.findAll();
    }
}
