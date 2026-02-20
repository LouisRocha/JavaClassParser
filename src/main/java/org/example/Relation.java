package org.example;

public class Relation {
    public String sourceClass;
    public String targetClass;
    public RelationKind kind;
    public String viaFile;
    public Relation(String sourceClass, String targetClass, RelationKind kind, String viaFile){
        this.sourceClass = sourceClass;
        this.targetClass = targetClass;
        this.kind = kind;
        this.viaFile = viaFile;
    }
    public String getSourceClass() { return sourceClass; }
    public String getTargetClass() { return targetClass; }
    public RelationKind getKind() { return kind; }
    public String getViaFile() { return viaFile; }
}
