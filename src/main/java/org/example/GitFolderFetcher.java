package org.example;

import java.util.*;

public class GitFolderFetcher implements Runnable {
    private final GithubHandler gh;

    public GitFolderFetcher(GithubHandler gh) {
        this.gh = gh;
    }

    @Override
    public void run() {
        try {
            List<String> paths = gh.listFiles();

            List<FileInfo> filesForGrid = new ArrayList<>();     // ALL files for the grid
            Map<String, String> javaSources = new LinkedHashMap<>(); // ONLY .java for parsing

            for (String p : paths) {
                int loc = 0;

                if (p.endsWith(".java")) {
                    // Count LOC and store source for the analyzer
                    String src = gh.getFileContent(p);
                    loc = countLines(src);
                    javaSources.put(p, src);
                } else if (isProbablyText(p)) {
                    // Optional: try to count lines for common text files; ignore failures
                    try {
                        loc = countLines(gh.getFileContent(p));
                    } catch (Exception ignore) { loc = 0; }
                } else {
                    // binary/unknown → keep as 0 lines so it renders (green)
                    loc = 0;
                }

                filesForGrid.add(new FileInfo(leaf(p), loc));
            }

            var bb = Blackboard.getInstance();
            bb.write(Blackboard.FILES, filesForGrid);               // all files go to the grid
            bb.write(Blackboard.SOURCE_BY_PATH, javaSources);       // only .java go to parser

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String leaf(String path) {
        int i = path.lastIndexOf('/');
        return i >= 0 ? path.substring(i + 1) : path;
    }

    private static int countLines(String s) {
        if (s == null || s.isEmpty()) return 0;
        int n = 1;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == '\n') n++;
        return n;
    }

    // Keep us from trying to decode obvious binaries; expand if you like
    private static boolean isProbablyText(String p) {
        String s = p.toLowerCase();
        return s.endsWith(".txt") || s.endsWith(".md") || s.endsWith(".xml") ||
                s.endsWith(".json")|| s.endsWith(".html")|| s.endsWith(".css") ||
                s.endsWith(".js")  || s.endsWith(".csv") || s.endsWith(".yml") ||
                s.endsWith(".yaml");
    }
}
