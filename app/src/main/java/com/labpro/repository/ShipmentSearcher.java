package com.labpro.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.labpro.model.entity.Courier;
import com.labpro.model.entity.DomesticShipment;
import com.labpro.model.entity.InternationalShipment;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.model.enums.ShipmentType;
import com.labpro.model.enums.SortOrder;

public class ShipmentSearcher <T extends Shipment> {
    private ShipmentRepository repository;

    public ShipmentSearcher(ShipmentRepository sr) {
        assert sr != null : "ShipmentRepository must not be null";
        this.repository = sr;
    }

    public void setRepository(ShipmentRepository repository){
        assert repository != null : "ShipmentRepository must not be null";
        assert repository instanceof ShipmentRepository : "Repository must be an instance of ShipmentRepository";
        this.repository = repository;
    }


    public Collection<? extends T> search(SearchCriteria sc) {
        assert sc != null : "SearchCriteria must not be null";
        List<Shipment> sourceList;
        if (this.repository != null && this.repository.entities != null) {
            sourceList = new ArrayList<>(this.repository.entities);
        } else {
            sourceList = new ArrayList<>();
        }

        List<Shipment> processingList = new ArrayList<>(sourceList);

        Map<String, Object> filterCriteria = sc.getCriteria();
        if (filterCriteria != null && !filterCriteria.isEmpty()) {
            List<Shipment> filteredList = new ArrayList<>();
            for (Shipment shipment : processingList) {
                boolean matchesAllCriteria = true;
                for (Map.Entry<String, Object> entry : filterCriteria.entrySet()) {
                    String key = entry.getKey();
                    Object value = entry.getValue();
                    boolean currentCriterionSatisfied = false;

                    if ("status".equals(key) && value instanceof ShipmentStatus) {
                        if (shipment.getStatus() == value) {
                            currentCriterionSatisfied = true;
                        }
                    } else if ("type".equals(key) && value instanceof ShipmentType) {
                        if (shipment.getType() != null && shipment.getType().equals(value)) {
                            currentCriterionSatisfied = true;
                        }
                    } else if ("courier".equals(key) && value instanceof Courier) {
                        if (shipment.getAssignedCourier() != null && shipment.getAssignedCourier().equals(value)) {
                            currentCriterionSatisfied = true;
                        }
                    } else if ("startDate".equals(key) && value instanceof LocalDateTime) {
                        if (shipment.getCreatedDate() != null && !shipment.getCreatedDate().isBefore((LocalDateTime) value)) {
                            currentCriterionSatisfied = true;
                        }
                    } else if ("endDate".equals(key) && value instanceof LocalDateTime) {
                        if (shipment.getCreatedDate() != null && !shipment.getCreatedDate().isAfter((LocalDateTime) value)) {
                            currentCriterionSatisfied = true;
                        }
                    } else if ("keyword".equals(key) && value instanceof String) {
                        String keyword = ((String) value).toLowerCase();
                        boolean keywordMatch = false;
                        if ((shipment.getId() != null && shipment.getId().toLowerCase().contains(keyword)) ||
                            (shipment.getSenderName() != null && shipment.getSenderName().toLowerCase().contains(keyword)) ||
                            (shipment.getRecipientName() != null && shipment.getRecipientName().toLowerCase().contains(keyword)) ||
                            (shipment.getDestination() != null && shipment.getDestination().toLowerCase().contains(keyword))) {
                            keywordMatch = true;
                        }
                        if (!keywordMatch) {
                            try {
                                int resiNumber = Integer.parseInt(keyword);
                                if (shipment.getNoResi() == resiNumber) {
                                    keywordMatch = true;
                                }
                            } catch (NumberFormatException e) {
                            }
                        }
                        if (keywordMatch) {
                            currentCriterionSatisfied = true;
                        }
                    }

                    if (!currentCriterionSatisfied) {
                        matchesAllCriteria = false;
                        break;
                    }
                }
                if (matchesAllCriteria) {
                    filteredList.add(shipment);
                }
            }
            processingList = filteredList;
        }

        Map<String, SortOrder> sortInstructions = sc.getSorting();
        if (sortInstructions != null && !sortInstructions.isEmpty() && !processingList.isEmpty()) {
            Map.Entry<String, SortOrder> firstSortRule = sortInstructions.entrySet().iterator().next();
            String sortField = firstSortRule.getKey();
            SortOrder sortDirection = firstSortRule.getValue();
            final SortOrder finalSortDirection = (sortDirection == null) ? SortOrder.ASC : sortDirection;

            processingList.sort((s1, s2) -> {
                int comparisonResult = 0;
                if ("createdDate".equals(sortField)) {
                    if (s1.getCreatedDate() == null && s2.getCreatedDate() == null) comparisonResult = 0;
                    else if (s1.getCreatedDate() == null) comparisonResult = -1;
                    else if (s2.getCreatedDate() == null) comparisonResult = 1;
                    else comparisonResult = s1.getCreatedDate().compareTo(s2.getCreatedDate());
                } else if ("status".equals(sortField)) {
                    if (s1.getStatus() == null && s2.getStatus() == null) comparisonResult = 0;
                    else if (s1.getStatus() == null) comparisonResult = -1;
                    else if (s2.getStatus() == null) comparisonResult = 1;
                    else comparisonResult = s1.getStatus().name().compareTo(s2.getStatus().name());
                } else if ("type".equals(sortField)) {
                    if (s1.getType() == null && s2.getType() == null) comparisonResult = 0;
                    else if (s1.getType() == null) comparisonResult = -1;
                    else if (s2.getType() == null) comparisonResult = 1;
                    else comparisonResult = s1.getType().name().compareTo(s2.getType().name());
                }
                return (finalSortDirection == SortOrder.ASC) ? comparisonResult : -comparisonResult;
            });
        }

        int pageNumber = sc.getPage();
        int pageSize = sc.getSize();

        if (pageSize > 0) {
            if (pageNumber < 0 || processingList.isEmpty()) {
                return new ArrayList<>();
            }
            int startIndex = pageNumber * pageSize;
            if (startIndex >= processingList.size()) {
                return new ArrayList<>();
            }
            int endIndex = Math.min(startIndex + pageSize, processingList.size());
            @SuppressWarnings("unchecked")
            List<T> typedSublist = (List<T>) processingList.subList(startIndex, endIndex);
            return new ArrayList<>(typedSublist);
        } else {
            @SuppressWarnings("unchecked")
            Collection<? extends T> result = (Collection<? extends T>) processingList;
            return result;
        }
    }
    
    public Collection<? extends DomesticShipment> searchDomestic(SearchCriteria criteria) {
        assert criteria != null : "SearchCriteria must not be null";
        Collection<? extends Shipment> results = search(criteria);
        if (results == null) {
            return new ArrayList<>();
        }
        return results.stream()
                .filter(DomesticShipment.class::isInstance)
                .map(DomesticShipment.class::cast)
                .collect(Collectors.toList());
    }
    
    public Collection<? extends InternationalShipment> searchInternational(SearchCriteria criteria) {
        assert criteria != null : "SearchCriteria must not be null";
        Collection<? extends Shipment> results = search(criteria);
        if (results == null) {
            return new ArrayList<>();
        }
        return results.stream()
                .filter(InternationalShipment.class::isInstance)
                .map(InternationalShipment.class::cast)
                .collect(Collectors.toList());
    }
}
