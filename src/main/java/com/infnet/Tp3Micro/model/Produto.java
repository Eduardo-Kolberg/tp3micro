package com.infnet.Tp3Micro.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("products")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Produto {

    @Id
    private Long id;
    private String name;
    private Double price;
}
