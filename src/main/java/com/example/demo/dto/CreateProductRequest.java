package com.example.demo.dto;

import java.util.List;
import java.util.Map;

public class CreateProductRequest {
    private String category;
    private List<Long> categoryIds;
    private Double price;
    private Map<String, String> name;
    private Map<String, String> description;

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public List<Long> getCategoryIds() { return categoryIds; }
    public void setCategoryIds(List<Long> categoryIds) { this.categoryIds = categoryIds; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public Map<String, String> getName() { return name; }
    public void setName(Map<String, String> name) { this.name = name; }
    public Map<String, String> getDescription() { return description; }
    public void setDescription(Map<String, String> description) { this.description = description; }
}
