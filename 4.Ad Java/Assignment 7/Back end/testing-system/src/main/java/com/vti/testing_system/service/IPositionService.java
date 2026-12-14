package com.vti.testing_system.service;

import com.vti.testing_system.entity.Position;

import java.util.List;

public interface IPositionService {
    List<Position> findAll();
}
