package com.wateedunexus.model;

/**
 * The education level a school operates at — chosen once at creation to auto-seed that
 * level's classes and subjects (see SchoolCurriculumService), matching the Cameroon
 * (Anglophone subsystem) curriculum structure.
 */
public enum SchoolLevel {
    PRE_NURSERY,
    NURSERY,
    PRIMARY,
    SECONDARY,
    UNIVERSITY
}
