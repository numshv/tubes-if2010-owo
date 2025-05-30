package com.labpro.repository;

import java.util.Map;
import com.labpro.model.enums.SortOrder;

public class SearchCriteria {

    private Map<String, Object> criteria;
    private Map<String, SortOrder> sorting;
    private int page;
    private int size;

    public SearchCriteria() {
        // TODO: Implementasi konstruktor default
    }

    public SearchCriteria addCriteria(String key, Object value) {
        // TODO: Implementasi metode ini
        return null;
    }

    public SearchCriteria addSort(String field, SortOrder order) {
        // TODO: Implementasi metode ini
        return null;
    }

    public SearchCriteria setPage(int page) {
        // TODO: Implementasi metode ini
        return null;
    }

    public SearchCriteria setSize(int size) {
        // TODO: Implementasi metode ini
        return null;
    }

    public Map<String, Object> getCriteria() {
        // TODO: Implementasi metode ini
        return null;
    }

    public Map<String, SortOrder> getSorting() {
        // TODO: Implementasi metode ini
        return null;
    }
}
