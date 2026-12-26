package com.example.car4u;

public class CarModel {
    public final int id;
    public final String brand;
    public final String name;
    public final int priceIls;
    public final String price;
    public final String fuelType;
    public final Integer horsepower;
    public final Integer rangeKm;
    public final int seats;
    public final String bodyType;
    public final String specs;
    public final String desc;

    public CarModel(
            int id,
            String brand,
            String name,
            int priceIls,
            String price,
            String fuelType,
            Integer horsepower,
            Integer rangeKm,
            int seats,
            String bodyType,
            String specs,
            String desc
    ) {
        this.id = id;
        this.brand = brand;
        this.name = name;
        this.priceIls = priceIls;
        this.price = price;
        this.fuelType = fuelType;
        this.horsepower = horsepower;
        this.rangeKm = rangeKm;
        this.seats = seats;
        this.bodyType = bodyType;
        this.specs = specs;
        this.desc = desc;
    }
}
