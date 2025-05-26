package com.labpro.model.base;

import java.time.LocalDateTime;

public interface SoftDeletable {

    public boolean isActive();

    public void setActive(boolean active);

    public LocalDateTime  getDeletedAt();

    public void  softDelete();
}
