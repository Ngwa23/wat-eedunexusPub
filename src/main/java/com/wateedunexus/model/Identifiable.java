package com.wateedunexus.model;

import java.io.Serializable;

/**
 * Implemented by all CRUD entities so the generic controller can set the id on update.
 * Extends Serializable so entities can be stored in the Redis cache (JDK serialization).
 */
public interface Identifiable extends Serializable {
    Long getId();
    void setId(Long id);
}
