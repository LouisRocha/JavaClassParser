package org.example;

import javiergs.tulip.GitHubHandler;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;

/** Minimal adapter over TULIP for a single GitHub folder URL. */
public class GithubHandler {
    private final String owner;
    private final String repo;
    private final String folderPath; // "" => repo root
    private final GitHubHandler tulip;

    /**
     * Accepts URLs like:
     *  https://github.com/owner/repo
     *  https://github.com/owner/repo/
     *  https://github.com/owner/repo/tree/main
     *  https://github.com/owner/repo/tree/main/src/utils
     * (branch part is ignored; TULIP uses default branch)
     */
    public GithubHandler(String githubUrl) {
        String u = githubUrl.trim().replaceAll("/+$", "");
        var m = Pattern
                .compile("^https?://github\\.com/([^/]+)/([^/]+)(?:/tree/[^/]+(?:/(.*))?)?$")
                .matcher(u);
        if (!m.find()) throw new IllegalArgumentException("Bad GitHub folder URL: " + githubUrl);

        this.owner = m.group(1);
        this.repo = m.group(2);
        this.folderPath = m.group(3) == null ? "" : m.group(3);

        this.tulip = new GitHubHandler(owner, repo);
    }

    public String owner()      { return owner; }
    public String repo()       { return repo; }
    public String folderPath() { return folderPath; }

    /** List the immediate files under the folder indicated by the URL. */
    public List<String> listFiles() throws IOException {
        return tulip.listFiles(folderPath);
    }

    /** Fetch raw text for a repo-relative file path, e.g., "src/Foo.java". */
    public String getFileContent(String repoRelativePath) throws IOException {
        return tulip.getFileContent(repoRelativePath);
    }
}
