package org.example;

import java.util.Set;

public final class ClassDescriptor {
    public final String name;              // simple class name
    public final String declaredInFile;    // repo-relative path
    public final Set<String> fieldTypes;   // types seen in fields  -> Aggregation
    public final Set<String> paramTypes;   // types seen in params  -> Dependency

    public ClassDescriptor(String name, String file,
                           Set<String> fieldTypes, Set<String> paramTypes) {
        this.name = name;
        this.declaredInFile = file;
        this.fieldTypes = fieldTypes;
        this.paramTypes = paramTypes;
    }
}