package org.example;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.*;
import java.util.*;
import java.util.stream.Collectors;

public class JavaParserAnalyzer implements Runnable {
    @Override
    public void run() {
        List<Relation> rels = new ArrayList<>();
        var bb = Blackboard.getInstance();
        Map<String,String> sources = bb.read(Blackboard.SOURCE_BY_PATH);
//        if (sources == null || sources.isEmpty()) return;

        Map<String,ClassDescriptor> classes = new LinkedHashMap<>();

        for (var e : sources.entrySet()) {
            String filePath = e.getKey(), code = e.getValue();

            CompilationUnit cu;
            try { cu = StaticJavaParser.parse(code); }
            catch (Exception ex) { ex.printStackTrace(); continue; }

            String pkg = cu.getPackageDeclaration().map(p -> p.getNameAsString()).orElse("");

            for (ClassOrInterfaceDeclaration decl : cu.findAll(ClassOrInterfaceDeclaration.class)) {
                String simple = decl.getNameAsString();

                Set<String> fieldTypes = decl.getFields().stream()
                        .map(f -> simplify(f.getElementType().asString()))
                        .map(JavaParserAnalyzer::simpleName)
                        .collect(Collectors.toCollection(LinkedHashSet::new));

                Set<String> paramTypes = new LinkedHashSet<>();
                decl.getMethods().forEach(m ->
                        m.getParameters().forEach(p -> paramTypes.add(simpleName(simplify(p.getType().asString())))));
                decl.getConstructors().forEach(c ->
                        c.getParameters().forEach(p -> paramTypes.add(simpleName(simplify(p.getType().asString())))));

                classes.put(simple, new ClassDescriptor(simple, filePath, fieldTypes, paramTypes));
            }
        }

        bb.write(Blackboard.CLASSES_BY_NAME, classes);

        // Build relations among discovered classes
        Set<String> known = classes.keySet(), builtins = builtIns();


        for (ClassDescriptor src : classes.values()) {
            for (String t : src.fieldTypes)
                if (!builtins.contains(t) && known.contains(t))
                    rels.add(new Relation(src.name, t, RelationKind.AGGREGATION, src.declaredInFile));

            for (String t : src.paramTypes)
                if (!builtins.contains(t) && known.contains(t))
                    rels.add(new Relation(src.name, t, RelationKind.DEPENDENCY, src.declaredInFile));
        }

        bb.write(Blackboard.RELATIONS, rels);
        Blackboard.getInstance().write(Blackboard.RELATIONS,rels);
    }
    private static String toFileKey(String classOrFileName) {
        // If given "App" -> "App.java"; if already "App.java" -> leave it.
        return classOrFileName.endsWith(".java") ? classOrFileName
                : classOrFileName + ".java";
    }

    private static String simplify(String t){
        if (t == null) return "";
        t = t.replaceAll("<.*?>",""); // strip generics
        t = t.replace("...", "[]");
        t = t.replace("[]", "");
        return t.trim();
    }
    private static String simpleName(String type){ int i=type.lastIndexOf('.'); return i>=0? type.substring(i+1):type; }
    private static Set<String> builtIns(){
        return Set.of("int","long","double","float","short","byte","char","boolean","void",
                "String","Object","List","ArrayList","Set","HashSet","Map","HashMap",
                "Deque","Queue","Optional");
    }
}
