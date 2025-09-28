package com.gb.weatherapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForecastResponse {
    private String location;
    private int days;
    private List<Integer> forecast;
    private List<String> source;
}
