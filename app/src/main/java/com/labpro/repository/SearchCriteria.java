package com.labpro.repository;

import java.util.HashMap;
import java.util.Map;
import com.labpro.model.enums.SortOrder;

import com.labpro.model.enums.SortOrder;

public class SearchCriteria {

    private Map<String, Object> criteria;
    private Map<String, SortOrder> sorting;
    private int page;
    private int size;

    public SearchCriteria() {
        this.criteria = new HashMap<>();
        this.sorting = new HashMap<>();
        this.page = 0;
        this.size = 0;
    }

    public SearchCriteria(int page, int size) {
        this.criteria = new HashMap<>();
        this.sorting = new HashMap<>();
        this.page = page;
        this.size = size;
    }

    public void addCriteria(String key, Object value) {
        criteria.put(key, value);
    }

    public void addSort(String field, SortOrder order) {
        sorting.put(field, order);
    }

    public void setPage(int page) {
        this.page = page;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getPage(){
        return this.page;
    }

    public int getSize(){
        return this.size;
    }

    public Map<String, Object> getCriteria() {
        return this.criteria;
    }

    public Map<String, SortOrder>getSorting() {
        return this.sorting;
    }
}
