package com.vti.testing_system.entity;

import com.vti.testing_system.converter.PositionNameConverter;
import com.vti.testing_system.enums.PositionName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "position")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Position {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "position_id")
    private Integer id;

    @Column(name = "position_name", nullable = false, unique = true)
    @Convert(converter = PositionNameConverter.class)
    private PositionName name;
}
