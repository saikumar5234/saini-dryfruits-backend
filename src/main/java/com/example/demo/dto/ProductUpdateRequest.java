package com.example.demo.dto;

import java.util.List;

public class ProductUpdateRequest {
    private String nameJson;
    private String descriptionJson;
    private String category;
    private List<Long> categoryIds;

    public String getNameJson() { return nameJson; }
    public void setNameJson(String nameJson) { this.nameJson = nameJson; }
    public String getDescriptionJson() { return descriptionJson; }
    public void setDescriptionJson(String descriptionJson) { this.descriptionJson = descriptionJson; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public List<Long> getCategoryIds() { return categoryIds; }
    public void setCategoryIds(List<Long> categoryIds) { this.categoryIds = categoryIds; }
}
