package com.labpro.util;

import java.util.List;

public class Page<T> {

    private List<T> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;

    public Page() {
        // TODO: Implementasi konstruktor default
    }

    public List<T> getContent() {
        // TODO: Implementasi metode ini
        return null;
    }

    public int getPageNumber() {
        // TODO: Implementasi metode ini
        return 0;
    }

    public int getPageSize() {
        // TODO: Implementasi metode ini
        return 0;
    }

    public long getTotalElements() {
        // TODO: Implementasi metode ini
        return 0L;
    }

    public int getTotalPages() {
        // TODO: Implementasi metode ini
        return 0;
    }

    public boolean hasNext() {
        // TODO: Implementasi metode ini
        return false;
    }

    public boolean hasPrevious() {
        // TODO: Implementasi metode ini
        return false;
    }
}
p