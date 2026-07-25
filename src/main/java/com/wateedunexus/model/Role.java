package com.wateedunexus.model;

public enum Role {
    SUPERADMIN, // highest tier — all admin powers (implies ADMIN)
    ADMIN,      // full access, including delete
    MANAGER,    // read + write (create/update), but NOT delete
    TEACHER,
    STUDENT,
    PARENT,
    PERSONNEL
}
